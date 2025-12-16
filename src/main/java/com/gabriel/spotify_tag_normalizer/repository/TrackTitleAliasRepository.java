package com.gabriel.spotify_tag_normalizer.repository;

import com.gabriel.spotify_tag_normalizer.domain.TrackTitleAlias;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TrackTitleAliasRepository extends JpaRepository<TrackTitleAlias, Long> {

    Optional<TrackTitleAlias> findByArtistNameIgnoreCaseAndOriginalTitleIgnoreCase(
            String artistName,
            String originalTitle
    );
}
