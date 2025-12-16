package com.gabriel.spotify_tag_normalizer.repository;

import com.gabriel.spotify_tag_normalizer.domain.TrackPreferredAlbum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TrackPreferredAlbumRepository extends JpaRepository<TrackPreferredAlbum, Long> {

    Optional<TrackPreferredAlbum> findByArtistNameIgnoreCaseAndTrackTitleIgnoreCase(
            String artistName,
            String trackTitle
    );
}
