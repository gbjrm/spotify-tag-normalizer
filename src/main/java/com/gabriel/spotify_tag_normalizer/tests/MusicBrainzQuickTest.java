package com.gabriel.spotify_tag_normalizer.tests;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class MusicBrainzQuickTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final String USER_AGENT = "spotify-tag-normalizer/1.0";

    public static void main(String[] args) throws Exception {
        String artist = "Lady Gaga";
        String album = "Born This Way"; // Pesquisa pelo álbum!

        // PASSO 1: Busca o MBID do Grupo de Lançamento (Release Group) do álbum "Born This Way"
        String releaseGroupId = searchReleaseGroup(artist, album);

        if (releaseGroupId != null) {
            System.out.println("------------------------------------------");
            System.out.println("Álbum principal encontrado: " + album);
            System.out.println("MBID do Grupo de Lançamento: " + releaseGroupId);
            System.out.println("------------------------------------------");

            // PASSO 2: Navega (Browse) para listar todas as versões (Releases) desse álbum
            listAllAlbumReleases(releaseGroupId);
        } else {
            System.out.println("------------------------------------------");
            System.out.println("Não foi possível encontrar o Release Group para " + artist + " - " + album);
            System.out.println("------------------------------------------");
        }
    }

    /**
     * Busca o MBID do Grupo de Lançamento (Release Group) a partir do nome do artista e álbum.
     */
    /**
     * Busca o MBID do Grupo de Lançamento (Release Group) a partir do nome do artista e álbum,
     * filtrando especificamente por type:album.
     */
    private static String searchReleaseGroup(String artist, String album) throws Exception {
        // NOVO FILTRO: Adicionamos AND type:album para buscar apenas o álbum de estúdio principal.
        String q = "releasegroup:" + quote(album) + " AND artist:" + quote(artist) + " AND type:album";

        String url = "https://musicbrainz.org/ws/2/release-group?query=" +
                URLEncoder.encode(q, StandardCharsets.UTF_8) +
                "&fmt=json&limit=1";

        // [O restante do código HTTP e parsing permanece o mesmo]

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT)
                .GET()
                .build();

        HttpResponse<String> resp = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 200) {
            throw new RuntimeException("MB error " + resp.statusCode() + ": " + resp.body());
        }

        JsonNode root = MAPPER.readTree(resp.body());
        JsonNode releaseGroups = root.path("release-groups");

        if (releaseGroups.isArray() && !releaseGroups.isEmpty()) {
            return releaseGroups.get(0).path("id").asText();
        }

        return null;
    }

    /**
     * Usa o MBID do Release Group para buscar e listar todas as versões (Releases) desse álbum.
     * (Mantido do código anterior, mas agora usa o MBID do Release Group encontrado)
     */
    private static void listAllAlbumReleases(String releaseGroupId) throws Exception {
        // Endpoint 'release/' usando o parâmetro de Browse 'release-group'
        String url = String.format(
                "https://musicbrainz.org/ws/2/release/?release-group=%s&fmt=json&limit=100",
                releaseGroupId
        );

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT)
                .GET()
                .build();

        HttpResponse<String> resp = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 200) {
            throw new RuntimeException("MB error " + resp.statusCode() + ": " + resp.body());
        }

        JsonNode root = MAPPER.readTree(resp.body());
        JsonNode releases = root.path("releases");

        if (releases.isArray() && !releases.isEmpty()) {
            System.out.println("Versões do Álbum (Releases):");
            releases.forEach(r -> {
                String title = r.path("title").asText();
                String date = r.path("date").asText("");
                String country = r.path("country").asText("N/A");
                String packaging = r.path("packaging").asText("");
                String status = r.path("status").asText("");

                System.out.printf("  - %s (Data: %s, País: %s, Status: %s, Tipo: %s)%n", title, date, country, status, packaging);
            });
            System.out.println("\nTotal de Releases Encontrados: " + releases.size());
        } else {
            System.out.println("Nenhuma versão de álbum encontrada para este grupo.");
        }
    }

    private static String quote(String s) {
        return "\"" + s.replace("\"", "") + "\"";
    }
}