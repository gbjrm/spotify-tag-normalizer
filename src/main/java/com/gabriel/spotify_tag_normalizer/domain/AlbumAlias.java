package com.gabriel.spotify_tag_normalizer.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "album_alias")
public class AlbumAlias {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String artistName; // opcional, mas útil pras regras por artista

    @Column(nullable = false)
    private String originalAlbum; // nome que veio do Spotify

    @Column(nullable = false)
    private String normalizedAlbum; // nome que você quer mandar pro Last.fm

    public AlbumAlias() {}

    public AlbumAlias(String artistName, String originalAlbum, String normalizedAlbum) {
        this.artistName = artistName;
        this.originalAlbum = originalAlbum;
        this.normalizedAlbum = normalizedAlbum;
    }

    public Long getId() { return id; }

    public String getArtistName() { return artistName; }
    public void setArtistName(String artistName) { this.artistName = artistName; }

    public String getOriginalAlbum() { return originalAlbum; }
    public void setOriginalAlbum(String originalAlbum) { this.originalAlbum = originalAlbum; }

    public String getNormalizedAlbum() { return normalizedAlbum; }
    public void setNormalizedAlbum(String normalizedAlbum) { this.normalizedAlbum = normalizedAlbum; }
}
