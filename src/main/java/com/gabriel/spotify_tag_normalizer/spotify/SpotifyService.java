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
import org.springframework.stereotype.Service;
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

    // 👉 URL do currently-playing (tem default, mas pode configurar no application.yml)
    @Value("${spotify.currently-playing-url:https://api.spotify.com/v1/me/player/currently-playing}")
    private String currentlyPlayingUrl;

    public SpotifyService(RestTemplateBuilder restTemplateBuilder,
                          SpotifyAuthService spotifyAuthService) {
        this.restTemplate = restTemplateBuilder.build();
        this.spotifyAuthService = spotifyAuthService;
    }

    /**
     * Busca as últimas faixas tocadas no Spotify usando a API /me/player/recently-played.
     * O "limit" é controlado pela URL configurada em application.yml
     * (ex.: https://api.spotify.com/v1/me/player/recently-played?limit=50).
     */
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
            if (item.getTrack() == null) {
                return;
            }

            Track track = new Track();

            // artista principal
            String artistName = item.getTrack().getArtists() != null
                    && !item.getTrack().getArtists().isEmpty()
                    ? item.getTrack().getArtists().get(0).getName()
                    : "Unknown Artist";

            track.setArtist(artistName);
            track.setTitle(item.getTrack().getName());

            if (item.getTrack().getAlbum() != null) {
                track.setAlbum(item.getTrack().getAlbum().getName());
            } else {
                track.setAlbum("Unknown Album");
            }

            // played_at vindo da API do Spotify (campo ISO 8601)
            try {
                if (item.getPlayed_at() != null) {
                    Instant playedAt = Instant.parse(item.getPlayed_at());
                    track.setPlayedAt(playedAt);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            result.add(track);
        });

        return result;
    }

    /**
     * Retorna a faixa que está tocando AGORA no Spotify (ou null se nada estiver tocando).
     * Usa o endpoint /me/player/currently-playing.
     */
    public Track getCurrentlyPlayingTrack() {
        log.info("Buscando música tocando AGORA no Spotify...");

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

        // Quando nada estiver tocando, Spotify costuma devolver 204 No Content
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

        // artista principal
        String artistName = "Unknown Artist";
        if (item.getArtists() != null && !item.getArtists().isEmpty()) {
            artistName = item.getArtists().get(0).getName();
        }

        track.setArtist(artistName);
        track.setTitle(item.getName());

        if (item.getAlbum() != null) {
            track.setAlbum(item.getAlbum().getName());
        } else {
            track.setAlbum("Unknown Album");
        }

        // Como o /currently-playing não traz um "played_at" pronto,
        // usamos o instante atual como hora da reprodução.
        track.setPlayedAt(Instant.now());

        return track;
    }

    // ✅ UMA PÁGINA do Spotify
    private List<Track> callRecentlyPlayed(Instant after) {
        try {
            String url = "https://api.spotify.com/v1/me/player/recently-played?limit=50";
            if (after != null) {
                url += "&after=" + after.toEpochMilli();
            }

            // 1) pega token do jeito que tu já faz hoje:
            String accessToken = getAccessTokenSomehow();
            // ^^^ substitui pelo teu código atual

            // 2) faz request do jeito que tu já faz hoje:
            String json = doGet(url, accessToken);
            // ^^^ substitui pelo teu código atual

            // 3) parseia com teu parser atual:
            return parseRecentlyPlayedJson(json);
            // ^^^ literalmente copia a lógica do teu getRecentlyPlayed()

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    // placeholders pra tu mapear pro teu código:
    private String getAccessTokenSomehow() { throw new UnsupportedOperationException(); }
    private String doGet(String url, String token) { throw new UnsupportedOperationException(); }
    private List<Track> parseRecentlyPlayedJson(String json) { throw new UnsupportedOperationException(); }



}
