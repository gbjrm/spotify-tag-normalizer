package com.gabriel.spotify_tag_normalizer.lastfm;

import com.gabriel.spotify_tag_normalizer.Track;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import com.gabriel.spotify_tag_normalizer.normalizer.AlbumNormalizer;


import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

@Service
public class LastFmService {



    private static final Logger log = LoggerFactory.getLogger(LastFmService.class);

    private final RestTemplate restTemplate;

    private final AlbumNormalizer albumNormalizer;


    @Value("${lastfm.api-key}")
    private String apiKey;

    @Value("${lastfm.api-secret}")
    private String apiSecret;

    @Value("${lastfm.session-key}")
    private String sessionKey;

    @Value("${lastfm.api-url:https://ws.audioscrobbler.com/2.0/}")
    private String apiUrl;

    public LastFmService(RestTemplateBuilder restTemplateBuilder, AlbumNormalizer albumNormalizer) {
        this.restTemplate = restTemplateBuilder.build();
        this.albumNormalizer = albumNormalizer;
    }

    /**
     * Scrobble de uma única música.
     */
    public boolean scrobbleTrack(Track track) {

        try {
            // usa o AlbumNormalizer pra decidir qual álbum mandar pro Last.fm
            String normalizedAlbum = albumNormalizer.normalizeAlbum(track);

            // DEBUG: ver o que o Spring está injetando
            log.info("[LastFm][DEBUG] apiKey='{}', sessionKey='{}'",
                    apiKey,
                    sessionKey);
            Map<String, String> params = new HashMap<>();

            // parâmetros obrigatórios da API
            params.put("method", "track.scrobble");
            params.put("api_key", apiKey);
            params.put("sk", sessionKey);
            params.put("artist", track.getArtist());
            params.put("track", track.getTitle());

            long timestampSeconds = track.getPlayedAtEpochMillis() / 1000L;
            params.put("timestamp", String.valueOf(timestampSeconds));

            // opcional: album
            // opcional: album (sempre usando o normalizado)
            if (normalizedAlbum != null && !normalizedAlbum.isBlank()) {
                params.put("album", normalizedAlbum);
            }


            // gera assinatura
            String apiSig = buildSignature(params);
            params.put("api_sig", apiSig);

            // formato da resposta
            params.put("format", "json");

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            params.forEach(body::add);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            HttpEntity<MultiValueMap<String, String>> entity =
                    new HttpEntity<>(body, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(apiUrl, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("[LastFm] Scrobble OK: {} - {} ({}) [{}]",
                        track.getArtist(),
                        track.getTitle(),
                        normalizedAlbum,
                        timestampSeconds);
                log.debug("[LastFm] Resposta: {}", response.getBody());
                return true;
            } else {
                log.warn("[LastFm] Falha no scrobble (HTTP {}): {}",
                        response.getStatusCodeValue(),
                        response.getBody());
                return false;
            }


        } catch (Exception e) {
            log.error("[LastFm] Erro ao scrobblar track: {} - {}",
                    track.getArtist(), track.getTitle(), e);
            return false;
        }

    }

    /**
     * Scrobble de uma lista de músicas (uma por request, por simplicidade).
     */
    public int scrobbleTracks(List<Track> tracks) {
        int success = 0;
        for (Track t : tracks) {
            boolean ok = scrobbleTrack(t);
            if (ok) {
                success++;
            }
        }
        log.info("[LastFm] Scrobbles concluídos. Sucesso: {}/{}", success, tracks.size());
        return success;
    }

    /**
     * Gera api_sig de acordo com o spec da Last.fm:
     * - ordenar parâmetros por nome (ASCII)
     * - concatenar name+value
     * - append secret no final
     * - md5 em hex
     */
    private String buildSignature(Map<String, String> params) {
        try {
            // NÃO incluir "format" nem "callback" na assinatura
            Map<String, String> filtered = new HashMap<>();
            for (Map.Entry<String, String> e : params.entrySet()) {
                String key = e.getKey();
                if ("format".equals(key) || "callback".equals(key)) {
                    continue;
                }
                filtered.put(key, e.getValue());
            }

            List<String> keys = new ArrayList<>(filtered.keySet());
            Collections.sort(keys);

            StringBuilder sb = new StringBuilder();
            for (String key : keys) {
                sb.append(key).append(filtered.get(key));
            }
            sb.append(apiSecret);

            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(sb.toString().getBytes(StandardCharsets.UTF_8));

            StringBuilder hex = new StringBuilder();
            for (byte b : digest) {
                String part = Integer.toHexString((b & 0xff));
                if (part.length() == 1) {
                    hex.append('0');
                }
                hex.append(part);
            }

            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("MD5 não disponível na JVM", e);
        }
    }
}
