package com.url.api.exception;

public class UrlNotFoundException extends RuntimeException {
    public UrlNotFoundException(String shortUrlCode) {
        super("Short URL not found for code: " + shortUrlCode);
    }
}
