package com.gabriel.spotify_tag_normalizer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Image {

    @JsonProperty("url")
    private String url;
    private Integer height;
    private Integer width;

    public Image() {}

    // ⭐ ESTE MÉTODO VAI RESOLVER O ERRO 'cannot find symbol method getUrl()'
    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    // ... (Getters e Setters de height/width)
}