package com.gabriel.spotify_tag_normalizer.controller;

import com.gabriel.spotify_tag_normalizer.Track;
import com.gabriel.spotify_tag_normalizer.spotify.SpotifyService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/spotify")
public class SpotifyController {

    private final SpotifyService spotifyService;

    public SpotifyController(SpotifyService spotifyService) {
        this.spotifyService = spotifyService;
    }

    @GetMapping("/recently-played")
    public List<Track> getRecentlyPlayed() {
        // aqui chamamos o método que realmente existe no SpotifyService
        return spotifyService.getRecentlyPlayed();
    }
}
