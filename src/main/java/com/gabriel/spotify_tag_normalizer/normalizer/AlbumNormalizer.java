package com.gabriel.spotify_tag_normalizer.normalizer;

import com.gabriel.spotify_tag_normalizer.Track;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Component
public class AlbumNormalizer {

    // Regras por (artista + álbum original)
    private final Map<ArtistAlbumKey, String> albumRules = new HashMap<>();

    // Regras por (artista + título da faixa)
    private final Map<ArtistTrackKey, String> trackRules = new HashMap<>();

    @PostConstruct
    public void init() {
        // 🔹 EXEMPLOS de regras de álbum (opcional)
        // registerAlbumRule("Lenny Kravitz", "5", "Greatest Hits");
        // registerAlbumRule("Lenny Kravitz", "Again", "Greatest Hits");

        // 🔹 Regras específicas para faixas da Agnes (singles indo para o álbum futuro)
        registerTrackRule("Agnes", "EGO", "BEAUTIFUL MADNESS");
        registerTrackRule("Agnes", "BALENCIAGA COVERED EYES", "BEAUTIFUL MADNESS");
        registerTrackRule("Agnes", "MILK", "BEAUTIFUL MADNESS");

        registerAlbumRule("Rina Sawayama", "SAWAYAMA", "SAWAYAMA (Deluxe Edition)");
        registerAlbumRule("Miley Cyrus", "Something Beautiful", "Something Beautiful (Deluxe)");

        registerAlbumRule("Charli xcx", "CRASH", "CRASH (Deluxe)");

        registerAlbumRule("Tove Lo", "Dirt Femme", "Dirt Femme (Extended Cut)");

        registerAlbumRule("Tove Lo", "Sunshine Kitty", "Sunshine Kitty (Paw Prints Edition)");


    }

    /**
     * Normaliza o álbum de uma faixa.
     * 1) Tenta regra específica por (artista + música)
     * 2) Se não achar, tenta regra por (artista + álbum original)
     * 3) Se nada bater, devolve o próprio album da track.
     */
    public String normalizeAlbum(Track track) {
        if (track == null) {
            return null;
        }

        String artist = safeLower(track.getArtist());
        String title  = safeLower(track.getTitle());
        String album  = track.getAlbum() != null ? track.getAlbum() : "";

        // 1️⃣ Regras específicas de MÚSICA (ex: Agnes - MILK -> BEAUTIFUL MADNESS)
        ArtistTrackKey trackKey = new ArtistTrackKey(artist, title);
        String fromTrackRule = trackRules.get(trackKey);
        if (fromTrackRule != null) {
            System.out.println("[AlbumNormalizer] Track rule HIT: "
                    + track.getArtist() + " - " + track.getTitle()
                    + " => " + fromTrackRule);
            return fromTrackRule;
        }

        // 2️⃣ Regras por (artista + álbum original)
        ArtistAlbumKey albumKey = new ArtistAlbumKey(artist, safeLower(album));
        String fromAlbumRule = albumRules.get(albumKey);
        if (fromAlbumRule != null) {
            return fromAlbumRule;
        }

        // 3️⃣ Sem regra -> devolve o próprio álbum
        return album;
    }

    // ---------- REGISTRO DE REGRAS ----------

    private void registerAlbumRule(String artist, String originalAlbum, String normalizedAlbum) {
        albumRules.put(
                new ArtistAlbumKey(safeLower(artist), safeLower(originalAlbum)),
                normalizedAlbum
        );
    }

    private void registerTrackRule(String artist, String title, String normalizedAlbum) {
        trackRules.put(
                new ArtistTrackKey(safeLower(artist), safeLower(title)),
                normalizedAlbum
        );
    }

    // ---------- HELPERS / KEYS ----------

    private String safeLower(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }

    private static class ArtistAlbumKey {
        private final String artist;
        private final String album;

        private ArtistAlbumKey(String artist, String album) {
            this.artist = artist;
            this.album = album;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ArtistAlbumKey)) return false;
            ArtistAlbumKey that = (ArtistAlbumKey) o;
            return Objects.equals(artist, that.artist)
                    && Objects.equals(album, that.album);
        }

        @Override
        public int hashCode() {
            return Objects.hash(artist, album);
        }
    }

    private static class ArtistTrackKey {
        private final String artist;
        private final String title;

        private ArtistTrackKey(String artist, String title) {
            this.artist = artist;
            this.title = title;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ArtistTrackKey)) return false;
            ArtistTrackKey that = (ArtistTrackKey) o;
            return Objects.equals(artist, that.artist)
                    && Objects.equals(title, that.title);
        }

        @Override
        public int hashCode() {
            return Objects.hash(artist, title);
        }
    }
}
