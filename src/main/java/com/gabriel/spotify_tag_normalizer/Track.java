    package com.gabriel.spotify_tag_normalizer;

    import java.time.Instant;

    public class Track {

        private String artist;
        private String title;
        private String album;
        private String albumImageUrl;
        private Instant playedAt;

        // ⭐ CONSTRUTOR VAZIO: Essencial para desserialização e uso com setters.
        public Track() {}

        // CONSTRUTOR COMPLETO: Mantenha se for usado.
        public Track(String artist, String title, String album, String albumImageUrl, Instant playedAt) {
            this.artist = artist;
            this.title = title;
            this.album = album;
            this.albumImageUrl = albumImageUrl;
            this.playedAt = playedAt;
        }

        // --- Getters e Setters ---
        public String getArtist() { return artist; }
        public void setArtist(String artist) { this.artist = artist; }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getAlbum() { return album; }
        public void setAlbum(String album) { this.album = album; }

        public String getAlbumImageUrl() { return albumImageUrl; }
        public void setAlbumImageUrl(String albumImageUrl) { this.albumImageUrl = albumImageUrl; }

        public Instant getPlayedAt() { return playedAt; }
        public void setPlayedAt(Instant playedAt) { this.playedAt = playedAt; }
    }