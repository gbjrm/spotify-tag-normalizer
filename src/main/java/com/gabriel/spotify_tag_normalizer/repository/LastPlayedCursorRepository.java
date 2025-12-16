package com.gabriel.spotify_tag_normalizer.repository;

import com.gabriel.spotify_tag_normalizer.domain.LastPlayedCursor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LastPlayedCursorRepository extends JpaRepository<LastPlayedCursor, Long> {
}