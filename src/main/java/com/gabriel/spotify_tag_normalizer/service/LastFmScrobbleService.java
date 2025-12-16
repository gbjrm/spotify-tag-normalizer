package com.gabriel.spotify_tag_normalizer.service; // Pacote novo

import com.gabriel.spotify_tag_normalizer.domain.PendingTrack;
import com.gabriel.spotify_tag_normalizer.Track; // Você precisará importar a sua classe Track original
import com.gabriel.spotify_tag_normalizer.lastfm.LastFmService;
import org.springframework.stereotype.Service;

@Service
public class LastFmScrobbleService {

    private final LastFmService lastFmService;

    // Injeta o serviço de baixo nível que acabamos de encontrar
    public LastFmScrobbleService(LastFmService lastFmService) {
        this.lastFmService = lastFmService;
    }

    /**
     * Envia a música aprovada (PendingTrack) para o Last.fm.
     */
    public boolean scrobble(PendingTrack pendingTrack) {

        // 1. Converte o PendingTrack (Dados Corrigidos) de volta para o objeto Track
        // O LastFmService espera o objeto Track, que é a sua estrutura principal.

        Track trackToSend = new Track();

        // Use os dados corrigidos ou os dados originais se não houver correção.
        // O PendingTrack já deve conter o nome do álbum corrigido no campo albumName.
        trackToSend.setArtist(pendingTrack.getArtistName());
        trackToSend.setTitle(pendingTrack.getTrackName());
        trackToSend.setAlbum(pendingTrack.getAlbumName()); // Este é o nome corrigido!

        // É crucial usar o timestamp original para o scrobble
        trackToSend.setPlayedAt(pendingTrack.getPlayedAt());

        // 2. Chama o método do seu LastFmService existente
        // Observe que o LastFmService ainda passará o track pelo AlbumNormalizer,
        // mas o nome do álbum em 'trackToSend' já é o corrigido pelo seu Front-end/Alias!
        return lastFmService.scrobbleTrack(pendingTrack);
    }
}