package com.gabriel.spotify_tag_normalizer.jobs;

import com.gabriel.spotify_tag_normalizer.Track;
import com.gabriel.spotify_tag_normalizer.normalizer.TrackNormalizationService;
import com.gabriel.spotify_tag_normalizer.spotify.LastPlayedStore;
import com.gabriel.spotify_tag_normalizer.spotify.SpotifyService;
import com.gabriel.spotify_tag_normalizer.storage.PendingScrobbleStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SpotifyPollingJob {

    private static final Logger log = LoggerFactory.getLogger(SpotifyPollingJob.class);

    private final SpotifyService spotifyService;
    private final TrackNormalizationService trackNormalizationService;
    private final PendingScrobbleStore pendingScrobbleStore;
    private final LastPlayedStore lastPlayedStore;

    // backfill pequeno pra garantir que não perde nada por delay do Spotify
    private static final Duration BACKFILL = Duration.ofMinutes(3);

    public SpotifyPollingJob(SpotifyService spotifyService,
                             TrackNormalizationService trackNormalizationService,
                             PendingScrobbleStore pendingScrobbleStore,
                             LastPlayedStore lastPlayedStore) {
        this.spotifyService = spotifyService;
        this.trackNormalizationService = trackNormalizationService;
        this.pendingScrobbleStore = pendingScrobbleStore;
        this.lastPlayedStore = lastPlayedStore;
    }

    @Scheduled(fixedDelay = 60_000)
    public void captureNewPlays() {
        try {
            List<Track> recent = spotifyService.getRecentlyPlayed();
            if (recent.isEmpty()) {
                log.info("[JOB] Nenhuma música recente.");
                return;
            }

            // cursor persistido (última música já processada)
            long lastMillis = lastPlayedStore.loadLastPlayedAt();
            Instant lastProcessed = (lastMillis <= 0)
                    ? null
                    : Instant.ofEpochMilli(lastMillis);

            // cutoff pra buscar um pouco antes (backfill)
            Instant cutoff = (lastProcessed == null)
                    ? Instant.EPOCH
                    : lastProcessed.minus(BACKFILL);

            // 1) pega do Spotify tudo dentro da janela (com backfill)
            List<Track> window = recent.stream()
                    .filter(t -> t.getPlayedAt() != null)
                    .filter(t -> t.getPlayedAt().isAfter(cutoff))
                    .sorted(Comparator.comparing(Track::getPlayedAt)) // mais antigo -> mais novo
                    .toList();

            if (window.isEmpty()) {
                log.info("[JOB] Nada dentro da janela de backfill.");
                return;
            }

            // O mais novo dentro da janela (usaremos pra avançar cursor sempre)
            Instant newestInWindow = window.get(window.size() - 1).getPlayedAt();

            // 2) filtro HARD: só o que é realmente >= lastProcessed
            // (>= evita perder empates de playedAt)
            List<Track> onlyNew = (lastProcessed == null)
                    ? window
                    : window.stream()
                    .filter(t -> !t.getPlayedAt().isAfter(lastProcessed)) // >=
                    .toList();

            if (onlyNew.isEmpty()) {
                // mesmo sem nada novo, avança cursor para o mais novo da janela
                lastPlayedStore.saveLastPlayedAt(newestInWindow);
                log.info("[JOB] Nada novo desde a última execução. Cursor avançado: " + newestInWindow);
                return;
            }

            // normaliza só as novas
            List<Track> normalized = onlyNew.stream()
                    .map(trackNormalizationService::normalizeTrack)
                    .toList();

            // dedupe contra o que já tá pendente (idempotência)
            List<Track> currentPending = pendingScrobbleStore.loadPending();
            Set<String> existingKeys = currentPending.stream()
                    .map(this::key)
                    .collect(Collectors.toSet());

            List<Track> newOnes = normalized.stream()
                    .filter(t -> existingKeys.add(key(t)))
                    .toList();

            if (newOnes.isEmpty()) {
                // BUGFIX: se tudo já estava pendente, NÃO pode voltar no próximo tick
                lastPlayedStore.saveLastPlayedAt(newestInWindow);
                log.info("[JOB] Novas faixas já estavam pendentes (dedupe). Cursor avançado: " + newestInWindow);
                return;
            }

            pendingScrobbleStore.appendPending(newOnes);

            // atualiza cursor pro playedAt mais recente da janela
            lastPlayedStore.saveLastPlayedAt(newestInWindow);

            // LOG LIMPO: só as novas adicionadas
            newOnes.forEach(t -> log.info(
                    "[JOB] NOVA -> {} - {} ({}) at {}",
                    t.getArtist(),
                    t.getTitle(),
                    t.getAlbum(),
                    t.getPlayedAt()
            ));

            System.out.println("[JOB] Adicionadas ao pending: " + newOnes.size()
                    + " | Cursor atualizado: " + newestInWindow);

        } catch (Exception e) {
            log.info("[JOB] Erro ao capturar recentemente tocadas:");
            e.printStackTrace();
        }
    }

    private String key(Track t) {
        // chave mais estável: artista + título + álbum + playedAt
        return safe(t.getArtist()) + "||" + safe(t.getTitle()) + "||" + safe(t.getAlbum())
                + "||" + t.getPlayedAt();
    }

    private String safe(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }
}
