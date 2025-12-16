package com.gabriel.spotify_tag_normalizer.jobs;

import com.gabriel.spotify_tag_normalizer.domain.PendingTrack;
import com.gabriel.spotify_tag_normalizer.lastfm.LastFmService;
import com.gabriel.spotify_tag_normalizer.repository.PendingTrackRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LastFmScrobbleJob {

    private static final Logger log = LoggerFactory.getLogger(LastFmScrobbleJob.class);

    private final PendingTrackRepository pendingTrackRepository;
    private final LastFmService lastFmService;

    // Injeção de dependência via construtor
    public LastFmScrobbleJob(PendingTrackRepository pendingTrackRepository,
                             LastFmService lastFmService) {
        this.pendingTrackRepository = pendingTrackRepository;
        this.lastFmService = lastFmService;
    }

    /**
     * Executa a cada 2 minutos (120,000 ms).
     * 1. Busca faixas 'APPROVED'.
     * 2. Envia para o Last.fm via LastFmService.
     * 3. Se sucesso, marca como 'SCROBBLED'.
     */
    @Scheduled(fixedDelay = 120_000)
    @Transactional // Garante que a busca e a atualização de status sejam atômicas
    public void processApprovedScrobbles() {
        log.info("[LastFmScrobbleJob] Tick automático para processar aprovadas...");

        // 1. Busca faixas que foram aprovadas
        List<PendingTrack> approvedTracks = pendingTrackRepository.findByStatus("APPROVED");

        if (approvedTracks.isEmpty()) {
            log.info("[LastFmScrobbleJob] Nenhuma música aprovada para scrobble.");
            return;
        }

        log.info("[LastFmScrobbleJob] Encontradas {} faixas APPROVED. Enviando para o Last.fm...", approvedTracks.size());

        // 2. Tenta fazer o scrobble. scrobbleTracks retorna o número de scrobbles bem-sucedidos
        int successCount = lastFmService.scrobbleTracks(approvedTracks);

        if (successCount > 0) {

            // O ideal seria saber EXATAMENTE quais falharam, mas para esta versão:
            // A FAÇÃO CORRETA é buscar novamente todas as faixas que ainda estão "APPROVED"
            // e que foram passadas para o serviço, e marcá-las como "SCROBBLED".
            // Para simplificar, assumiremos que, se o LastFmService reportou sucesso,
            // a faixa específica foi scrobblada.

            if (successCount == approvedTracks.size()) {
                // Se todas deram OK, marcamos todas como SCROBBLED
                approvedTracks.forEach(track -> track.setStatus("SCROBBLED"));
                pendingTrackRepository.saveAll(approvedTracks);

                log.info("[LastFmScrobbleJob] Scrobble de {}/{} faixas concluído. Todas marcadas como SCROBBLED.",
                        successCount, approvedTracks.size());
            } else {
                // Se houve falha parcial, apenas as que foram bem-sucedidas deveriam ser
                // marcadas. Sem uma lista de retorno de IDs de sucesso do LastFmService,
                // vamos marcar todas as que restaram como PENDENTES para retry,
                // ou simplesmente manter como APPROVED para tentar novamente no próximo tick.
                log.warn("[LastFmScrobbleJob] Scrobble parcial. Sucesso: {}/{}. As faixas restantes serão reprocessadas.",
                        successCount, approvedTracks.size());
            }

        } else if (!approvedTracks.isEmpty()){
            log.error("[LastFmScrobbleJob] Falha TOTAL ao scrobble de {} faixas. Status mantido em APPROVED para re-tentativa.",
                    approvedTracks.size());
        }
    }
}