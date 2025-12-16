package com.gabriel.spotify_tag_normalizer.lastfm;

import com.gabriel.spotify_tag_normalizer.domain.PendingTrack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

@Service
public class LastFmService {

    private static final Logger log = LoggerFactory.getLogger(LastFmService.class);

    private final RestTemplate restTemplate;

    // Você removeu o AlbumNormalizer do construtor, o que está correto,
    // pois o PendingTrack já está normalizado/corrigido por Alias.
    public LastFmService(RestTemplateBuilder restTemplateBuilder) {
        this.restTemplate = restTemplateBuilder.build();
    }

    @Value("${lastfm.api-key}")
    private String apiKey;

    @Value("${lastfm.api-secret}")
    private String apiSecret;

    @Value("${lastfm.session-key}")
    private String sessionKey;

    @Value("${lastfm.api-url:https://ws.audioscrobbler.com/2.0/}")
    private String apiUrl;

    /**
     * Scrobble de uma única música.
     * Usa o PendingTrack, que já contém o nome do álbum corrigido/normalizado.
     */
    public boolean scrobbleTrack(PendingTrack track) {
        // Assume que PendingTrack tem getArtistName(), getTrackName(), getAlbumName() e getPlayedAt()

        try {
            String correctedAlbum = track.getAlbumName();

            Map<String, String> params = new HashMap<>();

            // Parâmetros obrigatórios da API
            params.put("method", "track.scrobble");
            params.put("api_key", apiKey);
            params.put("sk", sessionKey);
            params.put("artist", track.getArtistName());
            params.put("track", track.getTrackName());

            // Converte Instant para segundos (Last.fm usa Unix Timestamp em segundos)
            long timestampSeconds = track.getPlayedAt().getEpochSecond();
            params.put("timestamp", String.valueOf(timestampSeconds));

            // Opcional: album
            if (correctedAlbum != null && !correctedAlbum.isBlank()) {
                params.put("album", correctedAlbum);
            }

            // Gera assinatura
            String apiSig = buildSignature(params);
            params.put("api_sig", apiSig);

            // Formato da resposta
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
                        track.getArtistName(),
                        track.getTrackName(),
                        correctedAlbum,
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
                    track.getArtistName(), track.getTrackName(), e);
            return false;
        }

    }

    /**
     * Scrobble de uma lista de músicas (uma por request, para o Job de Agendamento).
     */
    public int scrobbleTracks(List<PendingTrack> tracks) {
        int success = 0;
        for (PendingTrack t : tracks) {
            boolean ok = scrobbleTrack(t);
            if (ok) {
                success++;
            }
        }
        log.info("[LastFm] Scrobbles concluídos. Sucesso: {}/{}", success, tracks.size());
        return success;
    }

    /**
     * Gera api_sig de acordo com o spec da Last.fm.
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