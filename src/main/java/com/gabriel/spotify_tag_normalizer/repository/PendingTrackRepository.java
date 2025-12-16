package com.gabriel.spotify_tag_normalizer.repository;
import com.gabriel.spotify_tag_normalizer.domain.PendingTrack;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PendingTrackRepository extends JpaRepository<PendingTrack, String> {

    /**
     * Busca todas as músicas que estão esperando pela sua aprovação.
     */
    List<PendingTrack> findByStatus(String status);
}