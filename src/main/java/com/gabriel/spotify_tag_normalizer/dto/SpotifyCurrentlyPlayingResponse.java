package com.gabriel.spotify_tag_normalizer.dto;

import java.util.List;

/**
 * DTO mínimo para o endpoint:
 *   GET https://api.spotify.com/v1/me/player/currently-playing
 */
public class SpotifyCurrentlyPlayingResponse {

    private boolean is_playing;
    private Long progress_ms;
    private Item item;

    public boolean isIs_playing() {
        return is_playing;
    }

    public void setIs_playing(boolean is_playing) {
        this.is_playing = is_playing;
    }

    public Long getProgress_ms() {
        return progress_ms;
    }

    public void setProgress_ms(Long progress_ms) {
        this.progress_ms = progress_ms;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    // ----------------- inner classes -----------------

    public static class Item {
        private String id;
        private String name;
        private Album album;
        private List<Artist> artists;
        private Long duration_ms;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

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

        public List<Artist> getArtists() {
            return artists;
        }

        public void setArtists(List<Artist> artists) {
            this.artists = artists;
        }

        public Long getDuration_ms() {
            return duration_ms;
        }

        public void setDuration_ms(Long duration_ms) {
            this.duration_ms = duration_ms;
        }
    }

    public static class Album {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    public static class Artist {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
