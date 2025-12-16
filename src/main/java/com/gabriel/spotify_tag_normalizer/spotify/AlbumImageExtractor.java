package com.gabriel.spotify_tag_normalizer.spotify;

import com.gabriel.spotify_tag_normalizer.dto.SpotifyRecentlyPlayedResponse;
import com.gabriel.spotify_tag_normalizer.dto.SpotifyCurrentlyPlayingResponse;
import com.gabriel.spotify_tag_normalizer.dto.Image;

public class AlbumImageExtractor {

    // ⭐ CORRIGIDO: Usa SpotifyRecentlyPlayedResponse.SpotifyAlbum
    public static String getRecentlyPlayedAlbumImageUrl(SpotifyRecentlyPlayedResponse.SpotifyAlbum album) {
        if (album != null && album.getImages() != null && !album.getImages().isEmpty()) {
            return album.getImages().get(0).getUrl();
        }
        return null;
    }

    // ⭐ CORRIGIDO: Usa SpotifyCurrentlyPlayingResponse.Album
    public static String getCurrentlyPlayingAlbumImageUrl(SpotifyCurrentlyPlayingResponse.Album album) {
        if (album != null && album.getImages() != null && !album.getImages().isEmpty()) {
            return album.getImages().get(0).getUrl();
        }
        return null;
    }
}