package com.gabriel.spotify_tag_normalizer.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "track_preferred_album",
        uniqueConstraints = @UniqueConstraint(columnNames = {"artistName", "trackTitle"}))
public class TrackPreferredAlbum {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome do artista (como vem do Spotify / PendingTrack)
    private String artistName;

    // Nome da faixa (já pode ser o "corrigido" que você vê na tela)
    private String trackTitle;

    // Álbum que você quer forçar SEMPRE para essa faixa
    private String preferredAlbum;

    public TrackPreferredAlbum() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getArtistName() { return artistName; }
    public void setArtistName(String artistName) { this.artistName = artistName; }

    public String getTrackTitle() { return trackTitle; }
    public void setTrackTitle(String trackTitle) { this.trackTitle = trackTitle; }

    public String getPreferredAlbum() { return preferredAlbum; }
    public void setPreferredAlbum(String preferredAlbum) { this.preferredAlbum = preferredAlbum; }
}
