package com.gabriel.spotify_tag_normalizer.controller;

import com.gabriel.spotify_tag_normalizer.domain.PendingTrack;
import com.gabriel.spotify_tag_normalizer.lastfm.PendingScrobbleProcessor;
import com.gabriel.spotify_tag_normalizer.repository.PendingTrackRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;


@Controller
@RequestMapping("/api/approval")
public class PendingApprovalController {

    private static final Logger log = LoggerFactory.getLogger(PendingApprovalController.class);

    private final PendingTrackRepository pendingTrackRepository;
    private final PendingScrobbleProcessor pendingScrobbleProcessor;

    // CONSTRUTOR CORRIGIDO: Injeta as duas dependências
    public PendingApprovalController(
            PendingTrackRepository pendingTrackRepository,
            PendingScrobbleProcessor pendingScrobbleProcessor) {
        this.pendingTrackRepository = pendingTrackRepository;
        this.pendingScrobbleProcessor = pendingScrobbleProcessor;
    }

    // -------------------------------------------------------------------------
    // 1. ENDPOINT DE LEITURA (GET)
    // -------------------------------------------------------------------------

    @GetMapping // A URL será /approval
    public String getPendingTracks(Model model){
        // 1. Usa o método loadPendingForApproval do Processador
        List<PendingTrack> pendingTracks = pendingScrobbleProcessor.loadPendingForApproval();

        // 2. Adiciona a lista e a contagem ao modelo para ser acessível no HTML
        model.addAttribute("tracks", pendingTracks);
        model.addAttribute("count", pendingTracks.size()); // Adiciona a contagem para o header

        // 3. Retorna o nome do template HTML (src/main/resources/templates/approval.html)
        return "approval";
    }

    // -------------------------------------------------------------------------
    // 2. ENDPOINT DE APROVAÇÃO POR ID (POST)
    // -------------------------------------------------------------------------

    /**
     * Marca uma faixa como "APPROVED" (Aprovada).
     */
    @PostMapping("/approve/{trackId}")
    public String approveTrack(@PathVariable String trackId) {

        Optional<PendingTrack> trackOpt = pendingTrackRepository.findById(trackId);

        if (trackOpt.isEmpty()) {
            log.warn("Tentativa de aprovar faixa não encontrada: {}", trackId);
            return "redirect:/approval-page";
        }

        PendingTrack track = trackOpt.get();

        // Evita aprovar algo que já foi aprovado/ignorado/etc.
        if (!track.getStatus().equals("PENDING")) {
            log.warn("Faixa {} já está no status: {}", trackId, track.getStatus());
            return "redirect:/approval-page";
        }

        track.setStatus("APPROVED");
        pendingTrackRepository.save(track);

        log.info("Faixa APROVADA para scrobble: {} - {}",
                track.getArtistName(), track.getTrackName());

        return "redirect:/approval-page";
    }

    // -------------------------------------------------------------------------
    // 3. ENDPOINT DE APROVAÇÃO EM LOTE (POST /approve-all)
    // -------------------------------------------------------------------------

    /**
     * Aprova TODAS as faixas pendentes de uma só vez.
     */
    @PostMapping("/approve-all")
    public String approveAllPending() {
        // CHAMA O PROCESSADOR para executar a lógica de negócios
        int count = pendingScrobbleProcessor.approveAllPendingTracks();

        if (count > 0) {
            log.info("{} faixas aprovadas em lote.", count);
        } else {
            log.info("Nenhuma faixa PENDENTE para aprovar.");
        }
        return "redirect:/approval-page";
    }

    // -------------------------------------------------------------------------
    // 4. ENDPOINT DE EDIÇÃO DE DETALHES (POST /edit/{trackId})
    // -------------------------------------------------------------------------

    /**
     * Atualiza o nome do Álbum, Artista e/ou Título de uma faixa, sem mudar o status.
     * * @param trackId O ID da faixa.
     * @param newAlbumName O novo nome do álbum.
     * @param newArtistName O novo nome do artista. ⭐ NOVO
     * @param newTrackName O novo nome da música. ⭐ NOVO
     * @return Redireciona de volta para a lista.
     */
    @PostMapping("/edit/{trackId}")
    public String editTrackDetails( // ⭐ MÉTODO RENOMEADO
                                    @PathVariable String trackId,
                                    @RequestParam("albumName") String newAlbumName,
                                    @RequestParam("artistName") String newArtistName, // ⭐ NOVO PARÂMETRO
                                    @RequestParam("trackName") String newTrackName) { // ⭐ NOVO PARÂMETRO

        // Chama o Processador para executar a lógica de atualização
        pendingScrobbleProcessor.updateTrackDetails( // ⭐ NOVO MÉTODO NO PROCESSOR
                trackId,
                newArtistName,
                newTrackName,
                newAlbumName
        );

        // Redireciona para recarregar a página com o novo valor
        return "redirect:/approval-page";
    }
}