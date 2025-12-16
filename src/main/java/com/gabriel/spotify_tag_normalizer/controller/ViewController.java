/*
package com.gabriel.spotify_tag_normalizer.controller;

import com.gabriel.spotify_tag_normalizer.domain.PendingTrack;
import com.gabriel.spotify_tag_normalizer.lastfm.PendingScrobbleProcessor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class ViewController {

    private final PendingScrobbleProcessor pendingScrobbleProcessor;

    public ViewController(PendingScrobbleProcessor pendingScrobbleProcessor) {
        this.pendingScrobbleProcessor = pendingScrobbleProcessor;
    }

    // Endpoint de leitura da página inicial de aprovação
    @GetMapping("/approval-page")
    public String getApprovalPage(Model model){
        // O PendingScrobbleProcessor precisa ter um método público: loadPendingForApproval()
        List<PendingTrack> pendingTracks = pendingScrobbleProcessor.loadPendingForApproval();

        model.addAttribute("tracks", pendingTracks);
        model.addAttribute("count", pendingTracks.size());

        // Retorna o nome do template HTML
        return "approval";
    }
}*/
