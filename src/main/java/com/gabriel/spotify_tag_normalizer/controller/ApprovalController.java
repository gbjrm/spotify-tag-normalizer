package com.gabriel.spotify_tag_normalizer.controller;

import com.gabriel.spotify_tag_normalizer.domain.PendingTrack;
import com.gabriel.spotify_tag_normalizer.repository.PendingTrackRepository;
import com.gabriel.spotify_tag_normalizer.service.LastFmScrobbleService; // Novo serviço
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/approval")
public class ApprovalController {

    private final PendingTrackRepository pendingTrackRepository;
    private final LastFmScrobbleService lastFmScrobbleService; // Serviço que envia ao Last.fm

    public ApprovalController(PendingTrackRepository pendingTrackRepository,
                              LastFmScrobbleService lastFmScrobbleService) {
        this.pendingTrackRepository = pendingTrackRepository;
        this.lastFmScrobbleService = lastFmScrobbleService;
    }

    @GetMapping("/pending")
    public List<PendingTrack> getPendingTracks() {
        // Retorna todas as músicas com status "PENDING"
        return pendingTrackRepository.findByStatus("PENDING");
    }

    @PostMapping("/scrobble/{id}")
    public ResponseEntity<String> approveAndScrobble(@PathVariable String id) {
        return pendingTrackRepository.findById(id).map(track -> {

            // 1. Envia a música (com a tag corrigida) para o Last.fm
            boolean success = lastFmScrobbleService.scrobble(track);

            if (success) {
                // 2. Atualiza o status no DB para evitar re-scrobble
                track.setStatus("APPROVED");
                pendingTrackRepository.save(track);
                return ResponseEntity.ok("Scrobble aprovado e enviado com sucesso.");
            } else {
                return ResponseEntity.internalServerError().body("Falha ao enviar scrobble.");
            }
        }).orElse(ResponseEntity.notFound().build());
    }
}