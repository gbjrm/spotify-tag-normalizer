package com.gabriel.spotify_tag_normalizer.jobs;

import com.gabriel.spotify_tag_normalizer.Track;
import com.gabriel.spotify_tag_normalizer.domain.LastPlayedCursor;
import com.gabriel.spotify_tag_normalizer.domain.PendingTrack;
import com.gabriel.spotify_tag_normalizer.normalizer.AlbumNormalizer;
import com.gabriel.spotify_tag_normalizer.normalizer.TrackNormalizationService;
import com.gabriel.spotify_tag_normalizer.repository.LastPlayedCursorRepository;
import com.gabriel.spotify_tag_normalizer.repository.PendingTrackRepository;
import com.gabriel.spotify_tag_normalizer.spotify.SpotifyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Service
public class SpotifyPollingJob {

    private static final Logger log = LoggerFactory.getLogger(SpotifyPollingJob.class);

    private final AlbumNormalizer albumNormalizer;

    private final SpotifyService spotifyService;
    private final TrackNormalizationService trackNormalizationService;

    // --- Repositórios JPA ---
    private final PendingTrackRepository pendingTrackRepository;
    private final LastPlayedCursorRepository cursorRepository;

    private static final Duration BACKFILL = Duration.ofMinutes(3);

    // ----------------------------------------------------------------------------------
    // CONSTRUTOR
    // ----------------------------------------------------------------------------------

    /**
     * Construtor que injeta todas as dependências do Spring.
     */
    public SpotifyPollingJob(AlbumNormalizer albumNormalizer, SpotifyService spotifyService,
                             TrackNormalizationService trackNormalizationService,
                             PendingTrackRepository pendingTrackRepository,
                             LastPlayedCursorRepository cursorRepository) {
        this.albumNormalizer = albumNormalizer;
        this.spotifyService = spotifyService;
        this.trackNormalizationService = trackNormalizationService;
        this.pendingTrackRepository = pendingTrackRepository;
        this.cursorRepository = cursorRepository;
    }

    // ----------------------------------------------------------------------------------
    // MÉTODO PRINCIPAL (@Scheduled)
    // ----------------------------------------------------------------------------------

    /**
     * Método agendado (Polling) que é executado a cada 60 segundos (fixedDelay = 60_000).
     */
    @Scheduled(fixedDelay = 60_000)
    public void captureNewPlays() {
        try {
            // 1. CARREGAR CURSOR
            long lastMillis = cursorRepository.findById(1L)
                    .map(LastPlayedCursor::getLastPlayedAtMillis)
                    .orElse(0L);

            Instant lastProcessed = (lastMillis <= 0)
                    ? null
                    : Instant.ofEpochMilli(lastMillis);

            // 2. BUSCAR E FILTRAR (Lógica de Janela)
            List<Track> recent = spotifyService.getRecentlyPlayed();
            if (recent.isEmpty()) {
                log.info("[JOB] Nenhuma música recente.");
                return;
            }

            Instant cutoff = (lastProcessed == null)
                    ? Instant.EPOCH
                    : lastProcessed.minus(BACKFILL);

            List<Track> window = recent.stream()
                    .filter(t -> t.getPlayedAt() != null)
                    .filter(t -> t.getPlayedAt().isAfter(cutoff))
                    .sorted(Comparator.comparing(Track::getPlayedAt))
                    .toList();

            if (window.isEmpty()) {
                log.info("[JOB] Nada dentro da janela de backfill.");
                return;
            }

            Instant newestInWindow = window.get(window.size() - 1).getPlayedAt();

            List<Track> onlyNew = (lastProcessed == null)
                    ? window
                    : window.stream()
                    .filter(t -> t.getPlayedAt().isAfter(lastProcessed))
                    .toList();

            if (onlyNew.isEmpty()) {
                updateCursor(newestInWindow);
                log.info("[JOB] Nada novo desde a última execução. Cursor avançado: " + newestInWindow);
                return;
            }

            // 3. PROCESSAMENTO E SALVAMENTO

            List<Track> normalized = onlyNew.stream()
                    .map(trackNormalizationService::normalizeTrack)
                    .toList();

            int addedCount = 0;
            for (Track track : normalized) {


                log.info("[DEBUG JOB] {} - {} | albumImageUrl={}",
                        track.getArtist(), track.getTitle(), track.getAlbumImageUrl());

                String generatedId = key(track);

                // Deduping: Não salva se já existir
                if (pendingTrackRepository.existsById(generatedId)) {
                    log.info("[JOB] Duplicada ignorada: {}", track.getTitle());
                    continue;
                }

                // Aplica a regra de Alias para o Álbum (usando o AlbumNormalizer)
                String originalAlbum = track.getAlbum();
                String correctedAlbum = albumNormalizer.normalizeAlbum(track);

                // Converte e popula a Entidade Pendente
                PendingTrack pendingTrack = new PendingTrack();
                pendingTrack.setId(generatedId);
                pendingTrack.setTrackName(track.getTitle());
                pendingTrack.setArtistName(track.getArtist());
                pendingTrack.setAlbumName(correctedAlbum);

                // ⭐ NOVO CÓDIGO AQUI: Salva a URL da imagem
                pendingTrack.setAlbumImageUrl(track.getAlbumImageUrl()); // <-- DESCOMENTADO/ADICIONADO

                pendingTrack.setPlayedAt(track.getPlayedAt());
                pendingTrack.setStatus("PENDING");

                try {
                    pendingTrackRepository.save(pendingTrack);
                    addedCount++;
                    log.info("[JOB] PENDENTE -> {} - {} ({}) Corrigido: {}",
                            track.getArtist(), track.getTitle(), originalAlbum, correctedAlbum);
                } catch (Exception e) {
                    log.error("[JOB] FALHA NO SAVE DE TRACK: " + track.getTitle(), e);
                }
            }

            // 4. ATUALIZAÇÃO FINAL DO CURSOR
            updateCursor(newestInWindow);

            System.out.println("[JOB] Adicionadas ao pending: " + addedCount
                    + " | Cursor atualizado: " + newestInWindow);

        } catch (Exception e) {
            log.error("[JOB] Erro fatal ao capturar recentemente tocadas:", e);
        }
    }

    // ----------------------------------------------------------------------------------
    // MÉTODOS AUXILIARES
    // ----------------------------------------------------------------------------------

    /**
     * Gera uma chave primária composta e estável para a entidade PendingTrack.
     */
    private String key(Track t) {
        return safe(t.getArtist()) + "||" + safe(t.getTitle()) + "||" + safe(t.getAlbum())
                + "||" + t.getPlayedAt();
    }

    /**
     * Garante que uma String seja segura para ser usada em chaves.
     */
    private String safe(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }

    /**
     * Método auxiliar para salvar o novo valor do cursor no banco de dados.
     */
    private void updateCursor(Instant newestInWindow) {
        LastPlayedCursor cursor = cursorRepository.findById(1L).orElseGet(LastPlayedCursor::new);
        cursor.setLastPlayedAtMillis(newestInWindow.toEpochMilli());
        cursorRepository.save(cursor);
    }



}