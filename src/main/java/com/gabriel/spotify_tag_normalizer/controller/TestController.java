package com.gabriel.spotify_tag_normalizer.controller;

import com.gabriel.spotify_tag_normalizer.Track;
import com.gabriel.spotify_tag_normalizer.spotify.SpotifyService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/test")
public class TestController {

    private final SpotifyService spotifyService;

    public TestController(SpotifyService spotifyService) {
        this.spotifyService = spotifyService;
    }

    @GetMapping("/spotify")
    public List<Track> testSpotify() {
        return spotifyService.getRecentlyPlayed();
    }
}