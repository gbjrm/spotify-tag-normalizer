package com.gabriel.spotify_tag_normalizer.controller;

import com.gabriel.spotify_tag_normalizer.domain.AlbumAlias;
import com.gabriel.spotify_tag_normalizer.domain.PendingTrack;
import com.gabriel.spotify_tag_normalizer.domain.TrackPreferredAlbum;
import com.gabriel.spotify_tag_normalizer.domain.TrackTitleAlias;
import com.gabriel.spotify_tag_normalizer.repository.AlbumAliasRepository;
import com.gabriel.spotify_tag_normalizer.repository.PendingTrackRepository;
import com.gabriel.spotify_tag_normalizer.repository.TrackPreferredAlbumRepository;
import com.gabriel.spotify_tag_normalizer.repository.TrackTitleAliasRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class ApprovalPageController {

    private static final Logger log = LoggerFactory.getLogger(ApprovalPageController.class);

    private final PendingTrackRepository pendingTrackRepository;
    private final AlbumAliasRepository albumAliasRepository;
    private final TrackTitleAliasRepository trackTitleAliasRepository;
    private final TrackPreferredAlbumRepository trackPreferredAlbumRepository;

    public ApprovalPageController(PendingTrackRepository pendingTrackRepository,
                                  AlbumAliasRepository albumAliasRepository,
                                  TrackTitleAliasRepository trackTitleAliasRepository, TrackPreferredAlbumRepository trackPreferredAlbumRepository) {
        this.pendingTrackRepository = pendingTrackRepository;
        this.albumAliasRepository = albumAliasRepository;
        this.trackTitleAliasRepository = trackTitleAliasRepository;
        this.trackPreferredAlbumRepository = trackPreferredAlbumRepository;
    }

    // ====== GET DA PÁGINA ======
    @GetMapping("/approval-page")
    public String showApprovalPage(Model model) {

        List<PendingTrack> tracks = pendingTrackRepository.findByStatus("PENDING");

  

        model.addAttribute("tracks", tracks);
        model.addAttribute("count", tracks.size());

        return "approval";  // templates/approval.html
    }

    @PostMapping("/approval-page/edit-album/{id}")
    public String editAlbum(@PathVariable String id,
                            @RequestParam("albumName") String newAlbumName,
                            @RequestParam("scope") String scope,
                            RedirectAttributes redirectAttributes) {

        PendingTrack track = pendingTrackRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Track não encontrada: " + id));

        String artist        = track.getArtistName();
        String originalAlbum = track.getAlbumName();   // álbum que veio do Spotify
        String title         = track.getTrackName();   // título (já corrigido ou não)

        // Sempre atualiza o pending pra refletir no front
        track.setAlbumName(newAlbumName);
        pendingTrackRepository.save(track);

        if ("album".equalsIgnoreCase(scope)) {
            // -------- REGRA GLOBAL DE ÁLBUM (AlbumAlias) --------
            AlbumAlias alias = albumAliasRepository
                    .findByArtistNameIgnoreCaseAndOriginalAlbumIgnoreCase(artist, originalAlbum)
                    .orElseGet(() -> {
                        AlbumAlias a = new AlbumAlias();
                        a.setArtistName(artist);
                        a.setOriginalAlbum(originalAlbum);
                        return a;
                    });

            alias.setNormalizedAlbum(newAlbumName);
            albumAliasRepository.save(alias);

            redirectAttributes.addFlashAttribute(
                    "msg",
                    "Regra GLOBAL de álbum salva: [" + originalAlbum + "] → [" + newAlbumName + "]."
            );

        } else {
            // -------- REGRA POR FAIXA (TrackPreferredAlbum) --------
            TrackPreferredAlbum preferred = trackPreferredAlbumRepository
                    .findByArtistNameIgnoreCaseAndTrackTitleIgnoreCase(artist, title)
                    .orElseGet(() -> {
                        TrackPreferredAlbum t = new TrackPreferredAlbum();
                        t.setArtistName(artist);
                        t.setTrackTitle(title);
                        return t;
                    });

            preferred.setPreferredAlbum(newAlbumName);
            trackPreferredAlbumRepository.save(preferred);

            redirectAttributes.addFlashAttribute(
                    "msg",
                    "Álbum preferido salvo só para esta faixa."
            );
        }

        return "redirect:/approval-page";
    }



    // ====== SALVAR TÍTULO ======
    @PostMapping("/approval-page/edit-title/{id}")
    public String editTitle(@PathVariable String id,
                            @RequestParam("trackTitle") String newTitle,
                            RedirectAttributes redirectAttributes) {

        PendingTrack track = pendingTrackRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Track não encontrada: " + id));

        String artist = track.getArtistName();
        String originalTitle = track.getTrackName();

        TrackTitleAlias alias = trackTitleAliasRepository
                .findByArtistNameIgnoreCaseAndOriginalTitleIgnoreCase(artist, originalTitle)
                .orElseGet(() -> {
                    TrackTitleAlias a = new TrackTitleAlias();
                    a.setArtistName(artist);
                    a.setOriginalTitle(originalTitle);
                    return a;
                });

        alias.setNormalizedTitle(newTitle);
        trackTitleAliasRepository.save(alias);

        // Atualiza também o pending, pra refletir no front
        track.setTrackName(newTitle);
        pendingTrackRepository.save(track);

        redirectAttributes.addFlashAttribute("msg", "Título atualizado com sucesso.");
        return "redirect:/approval-page";
    }
}
