package com.gabriel.spotify_tag_normalizer.controller;

import com.gabriel.spotify_tag_normalizer.Track;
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

    // Ver o que está no pending_scrobbles.json
    @GetMapping("/pending")
    public ResponseEntity<List<Track>> getPending() {
        List<Track> pending = pendingScrobbleProcessor.loadPending();
        return ResponseEntity.ok(pending);
    }

    // Disparar scrobble de tudo que está pendente
    @PostMapping("/scrobble/pending")
    public ResponseEntity<String> scrobblePending() {
        pendingScrobbleProcessor.scrobbleAllPending();
        return ResponseEntity.ok("Scrobble disparado para todas as músicas pendentes (veja os logs).");
    }
}
