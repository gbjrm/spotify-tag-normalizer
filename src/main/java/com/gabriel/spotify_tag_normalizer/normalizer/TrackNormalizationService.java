package com.gabriel.spotify_tag_normalizer.normalizer;

import com.gabriel.spotify_tag_normalizer.Track;
import com.gabriel.spotify_tag_normalizer.dto.NormalizedTrackDto;
import com.gabriel.spotify_tag_normalizer.dto.SpotifyRecentlyPlayedResponse;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TrackNormalizationService {

    // Map simples: álbum original -> álbum "normalizado" (por ex., deluxe)
    private final Map<String, String> albumMappings = new HashMap<>();

    public TrackNormalizationService() {
        // EXEMPLOS – ajuste como quiser:
        albumMappings.put("STARFUCKER", "STARFUCKER (Deluxe)");
        albumMappings.put("Born This Way", "Born This Way (International Special Edition Version)");
        albumMappings.put("SAWAYAMA", "SAWAYAMA (Deluxe Edition)");

        // Pode ir adicionando mais...
    }

    /**
     * Versão original que você já tinha:
     * normaliza um item da resposta do Spotify e devolve um DTO com original/normalizado.
     */
    public NormalizedTrackDto normalize(SpotifyRecentlyPlayedResponse.Item item) {
        var track = item.getTrack();

        String trackName = track.getName();
        String originalAlbum = track.getAlbum() != null ? track.getAlbum().getName() : "Unknown Album";

        String artistName = "Unknown Artist";
        if (track.getArtists() != null && !track.getArtists().isEmpty()) {
            artistName = track.getArtists().get(0).getName();
        }

        String normalizedAlbum = albumMappings.getOrDefault(originalAlbum, originalAlbum);

        return new NormalizedTrackDto(
                artistName,
                trackName,
                originalAlbum,
                normalizedAlbum,
                item.getPlayed_at()
        );
    }

    /**
     * NOVO: normaliza um Track "simples" (nosso modelo interno).
     * Aqui a gente aplica o mapeamento de álbum e preserva os demais campos.
     */
    public Track normalizeTrack(Track track) {
        if (track == null) {
            return null;
        }

        String originalAlbum = track.getAlbum() != null ? track.getAlbum() : "Unknown Album";
        String normalizedAlbum = albumMappings.getOrDefault(originalAlbum, originalAlbum);

        Track normalized = new Track();
        normalized.setArtist(track.getArtist());
        normalized.setTitle(track.getTitle());
        normalized.setAlbum(normalizedAlbum);
        // preserva o playedAt (importantíssimo pro controle de duplicados)
        normalized.setPlayedAt(track.getPlayedAt());

        return normalized;
    }

    /**
     * NOVO: normaliza uma lista de Track.
     * É essa versão que o SpotifyPollingJob vai usar.
     */
    public List<Track> normalizeTracks(List<Track> tracks) {
        if (tracks == null) {
            return List.of();
        }
        return tracks.stream()
                .map(this::normalizeTrack)
                .collect(Collectors.toList());
    }
}
