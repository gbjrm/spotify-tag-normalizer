package com.gabriel.spotify_tag_normalizer.lastfm;

import com.gabriel.spotify_tag_normalizer.Track;
import com.gabriel.spotify_tag_normalizer.storage.PendingScrobbleStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class PendingScrobbleProcessor {

    private static final Logger log = LoggerFactory.getLogger(PendingScrobbleProcessor.class);

    private final PendingScrobbleStore pendingScrobbleStore;
    private final LastFmService lastFmService;

    public PendingScrobbleProcessor(PendingScrobbleStore pendingScrobbleStore,
                                    LastFmService lastFmService) {
        this.pendingScrobbleStore = pendingScrobbleStore;
        this.lastFmService = lastFmService;
    }

    public List<Track> loadPending() {
        List<Track> pending = pendingScrobbleStore.loadPending();
        return pending != null ? pending : Collections.emptyList();
    }

    public void scrobbleAllPending() {
        List<Track> pending = loadPending();

        if (pending.isEmpty()) {
            log.info("[PendingScrobbleProcessor] Nenhuma música pendente para scrobble.");
            return;
        }

        log.info("[PendingScrobbleProcessor] Encontradas {} músicas pendentes para scrobble.", pending.size());

        int success = lastFmService.scrobbleTracks(pending);

        if (success == pending.size()) {
            // tudo ok → limpa pendentes
            pendingScrobbleStore.savePending(Collections.emptyList());
            log.info("[PendingScrobbleProcessor] Todas as músicas foram scrobbladas com sucesso. Pendentes limpos.");
        } else {
            log.warn("[PendingScrobbleProcessor] Nem todas as músicas foram scrobbladas com sucesso. " +
                            "Sucesso: {}/{}. Não vou apagar o arquivo de pendentes para você poder investigar.",
                    success, pending.size());
        }
    }
}
