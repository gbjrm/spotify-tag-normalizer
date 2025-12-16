package com.gabriel.spotify_tag_normalizer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class SpotifyRecentlyPlayedResponse {

    private List<Item> items;

    public List<Item> getItems() {
        return items;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }

    //Classes internas que representam a resposta do Spotify

    public static class Item{
        private SpotifyTrack track;
        private String played_at;

        public SpotifyTrack getTrack() {
            return track;
        }

        public void setTrack(SpotifyTrack track) {
            this.track = track;
        }

        public String getPlayed_at() {
            return played_at;
        }

        public void setPlayed_at(String played_at) {
            this.played_at = played_at;
        }
    }

    public static class SpotifyTrack{

        private String name;
        private List<SpotifyArtist> artists;
        private SpotifyAlbum album;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public SpotifyAlbum getAlbum() {
            return album;
        }

        public void setAlbum(SpotifyAlbum album) {
            this.album = album;
        }

        public List<SpotifyArtist> getArtists() {
            return artists;
        }

        public void setArtists(List<SpotifyArtist> artists) {
            this.artists = artists;
        }
    }

    public static class SpotifyArtist{
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    public static class SpotifyAlbum{
        private String name;
        // ⭐ NOVO CAMPO
        // ⭐ GARANTIA DE DESSERIALIZAÇÃO
        @JsonProperty("images")
        private List<Image> images;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        // ⭐ NOVO GETTER (RESOLVE o erro 'cannot find symbol method getImages()')
        public List<Image> getImages() {
            return images;
        }

        public void setImages(List<Image> images) {
            this.images = images;
        }
    }


}
