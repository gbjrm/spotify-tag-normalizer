package com.gabriel.spotify_tag_normalizer;

public class Scrobble {

    private Track track;
    private long playedAtEpoch; //timestamp in seconds

    public long getPlayedAtEpoch() {
        return playedAtEpoch;
    }

    public void setPlayedAtEpoch(long playedAtEpoch) {
        this.playedAtEpoch = playedAtEpoch;
    }

    public Track getTrack() {
        return track;
    }

    public void setTrack(Track track) {
        this.track = track;
    }
}
