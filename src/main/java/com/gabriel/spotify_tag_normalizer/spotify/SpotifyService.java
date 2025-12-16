package com.gabriel.spotify_tag_normalizer.spotify;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import com.gabriel.spotify_tag_normalizer.SpotifyAuthService;
import com.gabriel.spotify_tag_normalizer.Track;
import com.gabriel.spotify_tag_normalizer.dto.SpotifyRecentlyPlayedResponse;
import com.gabriel.spotify_tag_normalizer.dto.SpotifyCurrentlyPlayingResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class SpotifyService {

    private static final Logger log = LoggerFactory.getLogger(SpotifyService.class);

    private final RestTemplate restTemplate;
    private final SpotifyAuthService spotifyAuthService;

    @Value("${spotify.recently-played-url}")
    private String recentlyPlayedUrl;

    @Value("${spotify.currently-playing-url:https://api.spotify.com/v1/me/player/currently-playing}")
    private String currentlyPlayingUrl;

    public SpotifyService(RestTemplateBuilder restTemplateBuilder,
                          SpotifyAuthService spotifyAuthService) {
        this.restTemplate = restTemplateBuilder.build();
        this.spotifyAuthService = spotifyAuthService;
    }

    // ----------------------------------------------------------------------------------
    // MÉTODOS PRINCIPAIS
    // ----------------------------------------------------------------------------------

    public List<Track> getRecentlyPlayed() {
        log.info("Buscando últimas músicas tocadas no Spotify (recently-played)...");

        String accessToken = spotifyAuthService.getAccessToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<SpotifyRecentlyPlayedResponse> response =
                restTemplate.exchange(
                        recentlyPlayedUrl,
                        HttpMethod.GET,
                        entity,
                        SpotifyRecentlyPlayedResponse.class
                );

        SpotifyRecentlyPlayedResponse body = response.getBody();
        if (body == null || body.getItems() == null || body.getItems().isEmpty()) {
            return Collections.emptyList();
        }

        List<Track> result = new ArrayList<>();

        body.getItems().forEach(item -> {
            SpotifyRecentlyPlayedResponse.SpotifyTrack spotifyTrack = item.getTrack();
            if (spotifyTrack == null) {
                return;
            }

            Track track = new Track();

            // Artista
            String artistName = (spotifyTrack.getArtists() != null && !spotifyTrack.getArtists().isEmpty())
                    ? spotifyTrack.getArtists().get(0).getName()
                    : "Unknown Artist";
            track.setArtist(artistName);

            // Título
            track.setTitle(spotifyTrack.getName());

            // Álbum + capa
            SpotifyRecentlyPlayedResponse.SpotifyAlbum albumDto = spotifyTrack.getAlbum();
            if (albumDto != null) {
                // nome do álbum vindo do Spotify
                track.setAlbum(albumDto.getName());

                String imageUrl = null;
                if (albumDto.getImages() != null && !albumDto.getImages().isEmpty()) {
                    imageUrl = AlbumImageExtractor.getRecentlyPlayedAlbumImageUrl(albumDto);
                }
                track.setAlbumImageUrl(imageUrl);
            } else {
                track.setAlbum("Unknown Album");
                track.setAlbumImageUrl(null);
            }

            // played_at
            try {
                if (item.getPlayed_at() != null) {
                    Instant playedAt = Instant.parse(item.getPlayed_at());
                    track.setPlayedAt(playedAt);
                }
            } catch (Exception e) {
                log.error("Erro ao fazer parse de played_at: {}", item.getPlayed_at(), e);
            }

            result.add(track);
        });

        return result;
    }

    public Track getCurrentlyPlayingTrack() {
        log.info("Buscando música tocando AGORA no Spotify...");

        // ... (código de request)

        String accessToken = spotifyAuthService.getAccessToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<SpotifyCurrentlyPlayingResponse> response =
                restTemplate.exchange(
                        currentlyPlayingUrl,
                        HttpMethod.GET,
                        entity,
                        SpotifyCurrentlyPlayingResponse.class
                );

        if (response.getStatusCode() == HttpStatus.NO_CONTENT) {
            log.info("[SpotifyService] Nada tocando (204).");
            return null;
        }

        SpotifyCurrentlyPlayingResponse body = response.getBody();

        if (body == null || !body.isIs_playing() || body.getItem() == null) {
            log.info("[SpotifyService] Nada tocando ou resposta sem item.");
            return null;
        }

        SpotifyCurrentlyPlayingResponse.Item item = body.getItem();
        Track track = new Track();

        String artistName = "Unknown Artist";
        if (item.getArtists() != null && !item.getArtists().isEmpty()) {
            artistName = item.getArtists().get(0).getName();
        }

        track.setArtist(artistName);
        track.setTitle(item.getName());

        // Álbum e Imagem (Usa Album, conforme seu DTO)
        SpotifyCurrentlyPlayingResponse.Album albumDto = item.getAlbum();
        if (albumDto != null) {
            track.setAlbum(albumDto.getName());

            // A chamada ao extractor aqui também depende dos logs acima para depurar
            track.setAlbumImageUrl(AlbumImageExtractor.getCurrentlyPlayingAlbumImageUrl(albumDto));
        } else {
            track.setAlbum("Unknown Album");
        }

        track.setPlayedAt(Instant.now());
        return track;
    }

    // ----------------------------------------------------------------------------------
    // MÉTODOS PLACEHOLDERS (MANTIDOS)
    // ----------------------------------------------------------------------------------

    // ... (Métodos auxiliares)

    private List<Track> callRecentlyPlayed(Instant after) {
        try {
            String url = "https://api.spotify.com/v1/me/player/recently-played?limit=50";
            if (after != null) {
                url += "&after=" + after.toEpochMilli();
            }

            String accessToken = getAccessTokenSomehow();
            String json = doGet(url, accessToken);
            return parseRecentlyPlayedJson(json);

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    private String getAccessTokenSomehow() { throw new UnsupportedOperationException(); }
    private String doGet(String url, String token) { throw new UnsupportedOperationException(); }
    private List<Track> parseRecentlyPlayedJson(String json) { throw new UnsupportedOperationException(); }
}