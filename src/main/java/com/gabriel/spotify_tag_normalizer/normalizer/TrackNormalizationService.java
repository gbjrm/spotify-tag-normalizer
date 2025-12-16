package com.gabriel.spotify_tag_normalizer.normalizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.gabriel.spotify_tag_normalizer.Track;
import com.gabriel.spotify_tag_normalizer.domain.AlbumAlias;
import com.gabriel.spotify_tag_normalizer.domain.TrackPreferredAlbum;
import com.gabriel.spotify_tag_normalizer.domain.TrackTitleAlias;
import com.gabriel.spotify_tag_normalizer.dto.NormalizedTrackDto;
import com.gabriel.spotify_tag_normalizer.dto.SpotifyRecentlyPlayedResponse;
import com.gabriel.spotify_tag_normalizer.repository.AlbumAliasRepository;
import com.gabriel.spotify_tag_normalizer.repository.TrackPreferredAlbumRepository;
import com.gabriel.spotify_tag_normalizer.repository.TrackTitleAliasRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TrackNormalizationService {

    private static final Logger log = LoggerFactory.getLogger(TrackNormalizationService.class);
    // Regras hardcoded antigas (opcional)
    private final Map<String, String> albumMappings = new HashMap<>();

    private final AlbumAliasRepository albumAliasRepository;
    private final TrackTitleAliasRepository trackTitleAliasRepository;
    private final TrackPreferredAlbumRepository trackPreferredAlbumRepository;

    public TrackNormalizationService(AlbumAliasRepository albumAliasRepository,
                                     TrackTitleAliasRepository trackTitleAliasRepository,
                                     TrackPreferredAlbumRepository trackPreferredAlbumRepository) {
        this.albumAliasRepository = albumAliasRepository;
        this.trackTitleAliasRepository = trackTitleAliasRepository;
        this.trackPreferredAlbumRepository = trackPreferredAlbumRepository;


    }

    // Se você ainda usa esse método em algum lugar:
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

    public Track normalizeTrack(Track track) {
        if (track == null) {
            return null;
        }

        String artist        = track.getArtist();
        String originalAlbum = track.getAlbum() != null ? track.getAlbum() : "Unknown Album";
        String originalTitle = track.getTitle() != null ? track.getTitle() : "Unknown Title";

        // ----------------------------------------------------
        // 1) NORMALIZA PRIMEIRO O TÍTULO (alias + remover sufixos)
        // ----------------------------------------------------
        String normalizedTitle = trackTitleAliasRepository
                .findByArtistNameIgnoreCaseAndOriginalTitleIgnoreCase(artist, originalTitle)
                .map(TrackTitleAlias::getNormalizedTitle)
                .orElse(originalTitle);


        track.setTitle(normalizedTitle); // a partir daqui, o título “oficial” é esse

        // ----------------------------------------------------
        // 2) DEPOIS decide o ÁLBUM
        //    2.1) primeiro: TrackPreferredAlbum (regra forte por faixa)
        //    2.2) se não tiver, cai para alias de álbum / mapping / original
        // ----------------------------------------------------
        String normalizedAlbum = trackPreferredAlbumRepository
                .findByArtistNameIgnoreCaseAndTrackTitleIgnoreCase(artist, normalizedTitle)
                .map(TrackPreferredAlbum::getPreferredAlbum)
                .orElseGet(() -> resolveAlbumByAliasOrMapping(artist, originalAlbum));

        track.setAlbum(normalizedAlbum);

        log.info("[NORM] artist='{}' | originalTitle='{}' | finalTitle='{}' | originalAlbum='{}' | finalAlbum='{}'",
                artist,
                originalTitle,
                track.getTitle(),
                originalAlbum,
                track.getAlbum());


        return track;

    }

    private String resolveAlbumByAliasOrMapping(String artist, String originalAlbum) {
        return albumAliasRepository
                .findByArtistNameIgnoreCaseAndOriginalAlbumIgnoreCase(artist, originalAlbum)
                .or(() -> albumAliasRepository.findByOriginalAlbumIgnoreCase(originalAlbum))
                .map(AlbumAlias::getNormalizedAlbum)
                .orElseGet(() -> albumMappings.getOrDefault(originalAlbum, originalAlbum));
    }



    public List<Track> normalizeTracks(List<Track> tracks) {
        if (tracks == null) {
            return List.of();
        }
        return tracks.stream()
                .map(this::normalizeTrack)
                .collect(Collectors.toList());
    }
}
