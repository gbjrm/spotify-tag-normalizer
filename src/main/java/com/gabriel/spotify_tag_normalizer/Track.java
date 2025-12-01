package com.gabriel.spotify_tag_normalizer;

import java.time.Instant;

public class Track {

    private String artist;
    private String title;
    private String album;

    // NOVO: quando a música foi tocada no Spotify
    private Instant playedAt;

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAlbum() {
        return album;
    }

    public void setAlbum(String album) {
        this.album = album;
    }

    public Instant getPlayedAt() {
        return playedAt;
    }

    public void setPlayedAt(Instant playedAt) {
        this.playedAt = playedAt;
    }

    // helper que vamos usar no job para comparar ordenado
    public long getPlayedAtEpochMillis() {
        return playedAt != null ? playedAt.toEpochMilli() : 0L;
    }
}
