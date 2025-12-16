package com.gabriel.spotify_tag_normalizer.lastfm;

import com.gabriel.spotify_tag_normalizer.domain.PendingTrack;
import com.gabriel.spotify_tag_normalizer.repository.PendingTrackRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PendingScrobbleProcessor {

    private static final Logger log = LoggerFactory.getLogger(PendingScrobbleProcessor.class);

    private final PendingTrackRepository pendingTrackRepository;
    private final LastFmService lastFmService;

    public PendingScrobbleProcessor(PendingTrackRepository pendingTrackRepository,
                                    LastFmService lastFmService) {
        this.pendingTrackRepository = pendingTrackRepository;
        this.lastFmService = lastFmService;
    }

    // -------------------------------------------------------------------------
    // 1. CARREGAMENTO DE PENDENTES (Resolve o erro do Controller)
    // -------------------------------------------------------------------------

    /**
     * Carrega todas as faixas com status PENDING para exibição na tela de aprovação.
     * @return Lista de faixas pendentes.
     */
    public List<PendingTrack> loadPendingForApproval() {
        return pendingTrackRepository.findByStatus("PENDING");
    }

    // -------------------------------------------------------------------------
    // 2. ATUALIZAÇÃO MANUAL (Resolve o erro do Controller)
    // -------------------------------------------------------------------------

    /**
     * Atualiza Artista, Título e Álbum de uma faixa pendente no banco de dados.
     */
    public void updateTrackDetails(String trackId, String newArtistName,
                                   String newTrackName, String newAlbumName) {

        pendingTrackRepository.findById(trackId).ifPresent(track -> {

            // 1. Atualiza os campos
            track.setArtistName(newArtistName.trim());
            track.setTrackName(newTrackName.trim());
            track.setAlbumName(newAlbumName.trim());

            // 2. Salva no DB
            pendingTrackRepository.save(track);

            log.info("[PROCESSOR] Detalhes da faixa atualizados manualmente. ID: {}", trackId);
        });
    }

    // -------------------------------------------------------------------------
    // 3. PROCESSAMENTO DE SCROBBLE (MÉTODOS EXISTENTES)
    // -------------------------------------------------------------------------

    /**
     * Aprova e processa todas as faixas pendentes.
     */
    public int approveAllPendingTracks() {
        List<PendingTrack> pending = pendingTrackRepository.findByStatus("PENDING");
        int count = 0;

        for (PendingTrack track : pending) {
            // ⭐ Lógica de scrobble deve estar aqui

            track.setStatus("APPROVED");
            pendingTrackRepository.save(track);
            count++;
        }

        log.info("[PROCESSOR] {} faixas foram aprovadas/processadas.", count);
        return count;
    }

    public void approve(String trackId) {
        // Lógica de aprovação
        pendingTrackRepository.findById(trackId).ifPresent(track -> {
            track.setStatus("APPROVED");
            // ... lógica de scrobble...
            pendingTrackRepository.save(track);
        });
    }
}