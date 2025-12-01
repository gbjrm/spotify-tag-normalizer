package com.gabriel.spotify_tag_normalizer.jobs;

import com.gabriel.spotify_tag_normalizer.lastfm.PendingScrobbleProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class LastFmScrobbleJob {



    private static final Logger log = LoggerFactory.getLogger(LastFmScrobbleJob.class);
    private final PendingScrobbleProcessor pendingScrobbleProcessor;

    public LastFmScrobbleJob(PendingScrobbleProcessor pendingScrobbleProcessor) {
        this.pendingScrobbleProcessor = pendingScrobbleProcessor;
    }

    //roda a cada 1 minutos
    @Scheduled(fixedDelay = 80_000)
    public void scrobblePendingAutomatically(){
        log.info("[LastFmScrobbleJob] Tick automático...");
        pendingScrobbleProcessor.scrobbleAllPending();;
    }
}
