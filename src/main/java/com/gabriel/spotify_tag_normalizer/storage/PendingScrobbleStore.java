package com.gabriel.spotify_tag_normalizer.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gabriel.spotify_tag_normalizer.Track;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service
public class PendingScrobbleStore {

    private static final String FILE_NAME = "pending_scrobbles.json";

    private final ObjectMapper objectMapper;

    // 👇 Em vez de new ObjectMapper(), usamos o que o Spring já configurou
    public PendingScrobbleStore(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Carrega a lista de faixas pendentes do arquivo JSON.
     */
    public List<Track> loadPending() {
        try {
            Path path = Paths.get(FILE_NAME);
            if (!Files.exists(path)) {
                return new ArrayList<>();
            }

            String json = Files.readString(path);
            return objectMapper.readValue(json, new TypeReference<List<Track>>() {});
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Sobrescreve o arquivo com a lista de faixas pendentes.
     */
    public void savePending(List<Track> tracks) {
        try {
            String json = objectMapper
                    .writerWithDefaultPrettyPrinter()
                    .writeValueAsString(tracks);

            Files.writeString(Paths.get(FILE_NAME), json);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Acrescenta faixas novas às pendentes já existentes.
     */
    public void appendPending(List<Track> newTracks) {
        List<Track> current = loadPending();
        current.addAll(newTracks);
        savePending(current);
    }
}
