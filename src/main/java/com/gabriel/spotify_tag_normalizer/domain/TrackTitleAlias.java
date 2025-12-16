package com.gabriel.spotify_tag_normalizer.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "TRACK_TITLE_ALIAS")
public class TrackTitleAlias {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String artistName;      // ex: "Garbage"
    private String originalTitle;   // ex: "Only Happy When It Rains - 2015 Remaster"
    private String normalizedTitle; // ex: "Only Happy When It Rains"

    public TrackTitleAlias() {}

    public TrackTitleAlias(String artistName, String originalTitle, String normalizedTitle) {
        this.artistName = artistName;
        this.originalTitle = originalTitle;
        this.normalizedTitle = normalizedTitle;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getArtistName() { return artistName; }
    public void setArtistName(String artistName) { this.artistName = artistName; }

    public String getOriginalTitle() { return originalTitle; }
    public void setOriginalTitle(String originalTitle) { this.originalTitle = originalTitle; }

    public String getNormalizedTitle() { return normalizedTitle; }
    public void setNormalizedTitle(String normalizedTitle) { this.normalizedTitle = normalizedTitle; }
}
