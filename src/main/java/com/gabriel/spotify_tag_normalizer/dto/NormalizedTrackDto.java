package com.gabriel.spotify_tag_normalizer.dto;

public class NormalizedTrackDto {

    private String artist;
    private String track;
    private String originalAlbum;
    private String normalizedAlbum;
    private String playedAt;

    public NormalizedTrackDto() {
    }

    public NormalizedTrackDto(String artist,
                              String track,
                              String originalAlbum,
                              String normalizedAlbum,
                              String playedAt) {
        this.artist = artist;
        this.track = track;
        this.originalAlbum = originalAlbum;
        this.normalizedAlbum = normalizedAlbum;
        this.playedAt = playedAt;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getTrack() {
        return track;
    }

    public void setTrack(String track) {
        this.track = track;
    }

    public String getOriginalAlbum() {
        return originalAlbum;
    }

    public void setOriginalAlbum(String originalAlbum) {
        this.originalAlbum = originalAlbum;
    }

    public String getNormalizedAlbum() {
        return normalizedAlbum;
    }

    public void setNormalizedAlbum(String normalizedAlbum) {
        this.normalizedAlbum = normalizedAlbum;
    }

    public String getPlayedAt() {
        return playedAt;
    }

    public void setPlayedAt(String playedAt) {
        this.playedAt = playedAt;
    }
}
