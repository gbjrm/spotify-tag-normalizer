package com.gabriel.spotify_tag_normalizer.controller;

// REMOVA este import:
// import com.gabriel.spotify_tag_normalizer.Track;

// ADICIONE este import (assumindo que sua entidade PendingTrack está em .domain):
import com.gabriel.spotify_tag_normalizer.domain.PendingTrack;

import com.gabriel.spotify_tag_normalizer.lastfm.PendingScrobbleProcessor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ScrobbleController {

    private final PendingScrobbleProcessor pendingScrobbleProcessor;

    public ScrobbleController(PendingScrobbleProcessor pendingScrobbleProcessor) {
        this.pendingScrobbleProcessor = pendingScrobbleProcessor;
    }
    // ... (restante do construtor)

    // Ver o que está no pending_scrobbles.json
    @GetMapping("/pending")
    public ResponseEntity<List<PendingTrack>> getPending() {

        // CORREÇÃO: Chamar o método correto para buscar PENDING
        List<PendingTrack> pending = pendingScrobbleProcessor.loadPendingForApproval();

        return ResponseEntity.ok(pending);
    }
    // ... (o método scrobblePending() não precisa de mudança)
}