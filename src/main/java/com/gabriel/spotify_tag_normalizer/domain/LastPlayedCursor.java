package com.gabriel.spotify_tag_normalizer.domain;

import jakarta.persistence.Entity; // Importante!
import jakarta.persistence.Id;

@Entity // ESTA ANOTAÇÃO DEVE ESTAR AQUI!
public class LastPlayedCursor {

    // Usamos ID fixo (1L) pois é sempre o mesmo cursor
    @Id
    private Long id = 1L;

    // O valor do timestamp em milissegundos
    private long lastPlayedAtMillis;

    // Construtor vazio para JPA
    public LastPlayedCursor() {}

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public long getLastPlayedAtMillis() {
        return lastPlayedAtMillis;
    }

    public void setLastPlayedAtMillis(long lastPlayedAtMillis) {
        this.lastPlayedAtMillis = lastPlayedAtMillis;
    }
}