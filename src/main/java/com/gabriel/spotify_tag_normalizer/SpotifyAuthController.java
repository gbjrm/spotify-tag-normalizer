package com.gabriel.spotify_tag_normalizer;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/spotify")
public class SpotifyAuthController {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${spotify.client-id}")
    private String clientId;

    @Value("${spotify.client-secret}")
    private String clientSecret;

    @Value("${spotify.redirect-uri}")
    private String redirectUri;

    @GetMapping("/login")
    public ResponseEntity<Void> login() {
        String scopes = String.join(" ",
                "user-read-recently-played",
                "user-read-currently-playing",
                "user-read-playback-state"
        );

        String url = "https://accounts.spotify.com/authorize" +
                "?client_id=" + URLEncoder.encode(clientId, StandardCharsets.UTF_8) +
                "&response_type=code" +
                "&redirect_uri=" + URLEncoder.encode(redirectUri, StandardCharsets.UTF_8) +
                "&scope=" + URLEncoder.encode(scopes, StandardCharsets.UTF_8) +
                "&show_dialog=true";

        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, url)
                .build();
    }

    @GetMapping("/callback")
    public ResponseEntity<String> callback(@RequestParam("code") String code) {
        String tokenUrl = "https://accounts.spotify.com/api/token";

        String body =
                "grant_type=authorization_code" +
                        "&code=" + URLEncoder.encode(code, StandardCharsets.UTF_8) +
                        "&redirect_uri=" + URLEncoder.encode(redirectUri, StandardCharsets.UTF_8) +
                        "&client_id=" + URLEncoder.encode(clientId, StandardCharsets.UTF_8) +
                        "&client_secret=" + URLEncoder.encode(clientSecret, StandardCharsets.UTF_8);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        ResponseEntity<JsonNode> response = restTemplate.exchange(
                tokenUrl, HttpMethod.POST, new HttpEntity<>(body, headers), JsonNode.class);

        JsonNode json = response.getBody();
        if (json == null) return ResponseEntity.status(500).body("Sem resposta do Spotify");

        String refresh = json.has("refresh_token") ? json.get("refresh_token").asText() : null;
        String scope = json.has("scope") ? json.get("scope").asText() : "(sem scope no retorno)";

        return ResponseEntity.ok(
                "SCOPES concedidos: " + scope + "\n\n" +
                        "REFRESH TOKEN NOVO:\n" + refresh + "\n\n" +
                        "Copie esse refresh token pro application.yml"
        );
    }
}
