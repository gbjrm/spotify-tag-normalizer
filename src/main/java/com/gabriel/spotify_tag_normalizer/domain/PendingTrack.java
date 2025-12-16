package com.gabriel.spotify_tag_normalizer.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.Instant;

@Entity
public class PendingTrack {

    @Id
    private String id;

    @Column(length = 512)
    private String albumImageUrl; // ⭐ MANTENHA SOMENTE ESTE CAMPO

    private String trackName;
    private String artistName;
    private String albumName;

    // CAMPO algumImageUrl REMOVIDO! ❌

    private Instant playedAt;

    private String status = "PENDING";

    public PendingTrack() {
    }

    // ⭐ CONSTRUTOR CORRIGIDO: Agora usa o nome correto 'albumImageUrl'
    public PendingTrack(String id, String trackName, String artistName, String albumName, String albumImageUrl, Instant playedAt, String status) {
        this.id = id;
        this.trackName = trackName;
        this.artistName = artistName;
        this.albumName = albumName;
        this.albumImageUrl = albumImageUrl; // AGORA É O NOME CORRETO
        this.playedAt = playedAt;
        this.status = status;
    }

    // --- Métodos Corrigidos ---

    // Remova os métodos getAlgumImageUrl e setAlgumImageUrl

    public String getAlbumImageUrl() { return albumImageUrl; } // ⭐ MANTIDO
    public void setAlbumImageUrl(String albumImageUrl) { this.albumImageUrl = albumImageUrl; } // ⭐ MANTIDO

    // ... (restante dos getters e setters)

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTrackName() { return trackName; }
    public void setTrackName(String trackName) { this.trackName = trackName; }
    public String getArtistName() { return artistName; }
    public void setArtistName(String artistName) { this.artistName = artistName; }
    public String getAlbumName() { return albumName; }
    public void setAlbumName(String albumName) { this.albumName = albumName; }
    public Instant getPlayedAt() { return playedAt; }
    public void setPlayedAt(Instant playedAt) { this.playedAt = playedAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}