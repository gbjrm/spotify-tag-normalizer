package com.gabriel.spotify_tag_normalizer;

import com.fasterxml.jackson.databind.JsonNode;
import com.gabriel.spotify_tag_normalizer.spotify.SpotifyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

@Service
public class SpotifyAuthService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String clientId;
    private final String clientSecret;
    private static final Logger log = LoggerFactory.getLogger(SpotifyService.class);

    // Refresh token fixo (vem daquele POST que você fez)
    private String refreshToken;

    // Access token em memória + horário de expiração
    private String accessToken;
    private Instant accessTokenExpiresAt;

    public SpotifyAuthService(
            @Value("${spotify.client-id}") String clientId,
            @Value("${spotify.client-secret}") String clientSecret,
            @Value("${spotify.refresh-token}") String refreshToken
    ) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.refreshToken = refreshToken;
    }

    /**
     * Retorna sempre um access token válido.
     * Se não existir ou tiver expirado, faz refresh.
     */
    public synchronized String getAccessToken() {
        if (accessToken == null ||
                accessTokenExpiresAt == null ||
                Instant.now().isAfter(accessTokenExpiresAt.minusSeconds(60))) {
            refreshAccessToken();
        }
        return accessToken;
    }

    private void refreshAccessToken() {
        String url = "https://accounts.spotify.com/api/token";

        // Monta o corpo IGUAL ao curl (só que grant_type=refresh_token)
        String body =
                "grant_type=refresh_token" +
                        "&refresh_token=" + URLEncoder.encode(refreshToken, StandardCharsets.UTF_8) +
                        "&client_id=" + URLEncoder.encode(clientId, StandardCharsets.UTF_8) +
                        "&client_secret=" + URLEncoder.encode(clientSecret, StandardCharsets.UTF_8);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        ResponseEntity<JsonNode> response =
                restTemplate.exchange(url, HttpMethod.POST, entity, JsonNode.class);

        JsonNode json = response.getBody();
        if (json == null || !json.has("access_token")) {
            throw new IllegalStateException("Não foi possível obter novo access token do Spotify");
        }

        this.accessToken = json.get("access_token").asText();
        int expiresIn = json.get("expires_in").asInt();
        this.accessTokenExpiresAt = Instant.now().plusSeconds(expiresIn);

        if (json.has("refresh_token")) {
            this.refreshToken = json.get("refresh_token").asText();
        }

        log.info("Novo access token obtido. Expira em " + expiresIn + " segundos.");
    }

}
