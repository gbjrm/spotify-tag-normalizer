package com.gabriel.spotify_tag_normalizer.repository;

import com.gabriel.spotify_tag_normalizer.domain.AlbumAlias;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AlbumAliasRepository extends JpaRepository<AlbumAlias, Long> {

    Optional<AlbumAlias> findByArtistNameIgnoreCaseAndOriginalAlbumIgnoreCase(
            String artistName,
            String originalAlbum
    );

    Optional<AlbumAlias> findByOriginalAlbumIgnoreCase(String originalAlbum);
}
