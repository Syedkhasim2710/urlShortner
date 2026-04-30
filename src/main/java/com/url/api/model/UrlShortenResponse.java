package com.url.api.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UrlShortenResponse {
    private String originalUrl;
    private String shortUrl;
}
