package com.gabriel.spotify_tag_normalizer.spotify;

import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;

@Service
public class LastPlayedStore {

    private static final String FILE_NAME = "last_played_at.txt";

    public long loadLastPlayedAt() {
        try {
            Path path = Paths.get(FILE_NAME);
            if (!Files.exists(path)) return 0L;

            String raw = Files.readString(path).trim();
            if (raw.isEmpty()) return 0L;

            // 1) tenta ler como long (formato novo)
            try {
                return Long.parseLong(raw);
            } catch (NumberFormatException ignored) {
                // 2) fallback: formato antigo ISO -> converte pra long e migra arquivo
                Instant iso = Instant.parse(raw);
                long millis = iso.toEpochMilli();
                saveLastPlayedAt(Instant.ofEpochMilli(millis)); // regrava no formato novo
                return millis;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return 0L;
        }
    }

    public void saveLastPlayedAt(Instant playedAt) {
        try {
            long millis = playedAt.toEpochMilli();
            Files.writeString(Paths.get(FILE_NAME), String.valueOf(millis));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
