package com.gabriel.spotify_tag_normalizer;

import com.gabriel.spotify_tag_normalizer.normalizer.AlbumNormalizer;
import com.gabriel.spotify_tag_normalizer.spotify.SpotifyService;
import com.gabriel.spotify_tag_normalizer.storage.PendingScrobbleStore;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.List;

@SpringBootApplication
@EnableScheduling
public class SpotifyTagNormalizerApplication implements CommandLineRunner {

	private final SpotifyService spotifyService;
	private final AlbumNormalizer albumNormalizer;
	private final PendingScrobbleStore pendingScrobbleStore;

	public SpotifyTagNormalizerApplication(
			SpotifyService spotifyService,
			AlbumNormalizer albumNormalizer,
			PendingScrobbleStore pendingScrobbleStore
	) {
		this.spotifyService = spotifyService;
		this.albumNormalizer = albumNormalizer;
		this.pendingScrobbleStore = pendingScrobbleStore;
	}

	public static void main(String[] args) {
		SpringApplication.run(SpotifyTagNormalizerApplication.class, args);
	}

	@Override
	public void run(String... args) {
		System.out.println("Buscando últimas músicas tocadas no Spotify...");

		List<Track> tracks = spotifyService.getRecentlyPlayed();

		System.out.println("Resultado:");
		tracks.forEach(track -> {
			String normalizedAlbum = albumNormalizer.normalizeAlbum(track);

			// 👇 IMPORTANTÍSSIMO:
			// se o normalizer NÃO altera o objeto, tu precisa setar aqui
			track.setAlbum(normalizedAlbum);

			System.out.printf("%s - %s (%s -> %s)%n",
					track.getArtist(),
					track.getTitle(),
					track.getAlbum(),
					normalizedAlbum
			);
		});

		// 👇 SALVA TODAS COMO PENDENTES
		pendingScrobbleStore.savePending(tracks);
		System.out.println("Pendentes salvas: " + tracks.size());
	}
}
