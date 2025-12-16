package com.gabriel.spotify_tag_normalizer.dto;

import java.util.List;

// ⭐ GARANTA QUE com.gabriel.spotify_tag_normalizer.dto.Image EXISTA
// Se a imagem for importada de java.awt, isso causará erros de getUrl()
// import com.gabriel.spotify_tag_normalizer.dto.Image;

/**
 * DTO para o endpoint: /me/player/currently-playing
 */
public class SpotifyCurrentlyPlayingResponse {

    private boolean is_playing;
    private Item item;
    // ... outros campos (progress_ms)

    public boolean isIs_playing() { // ⭐ Resolve o erro 'isIs_playing()'
        return is_playing;
    }

    public void setIs_playing(boolean is_playing) {
        this.is_playing = is_playing;
    }

    public Item getItem() { // ⭐ Resolve o erro 'getItem()'
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    // ----------------- inner classes -----------------

    public static class Item {
        private String name;
        private Album album;
        private List<Artist> artists;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Album getAlbum() {
            return album;
        }

        public void setAlbum(Album album) {
            this.album = album;
        }

        public List<Artist> getArtists() { // Resolve 'getArtists()'
            return artists;
        }

        public void setArtists(List<Artist> artists) {
            this.artists = artists;
        }
    }

    public static class Album {
        private String name; // ⭐ Adicionado (Resolve 'getName()' em SpotifyService)
        private List<Image> images; // Lista de imagens (Assume que List<Image> é usado)

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public List<Image> getImages() { // Resolve o erro 'getImages()'
            return images;
        }

        public void setImages(List<Image> images) {
            this.images = images;
        }
    }

    public static class Artist {
        private String name;
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }
}