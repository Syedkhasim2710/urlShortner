package com.url.api.controller;

import com.url.api.model.UrlShortenRequest;
import com.url.api.model.UrlShortenResponse;
import com.url.api.model.ErrorResponse;
import com.url.api.service.UrlShortenerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Slf4j
@Tag(name = "URL Shortener", description = "Endpoints for creating and resolving short URLs")
@RestController
@RequestMapping("/") // Keep redirect endpoint at the root for the shortest possible URL
public class UrlShortenerController {

    private final UrlShortenerService urlShortenerService;

    public UrlShortenerController(UrlShortenerService urlShortenerService) {
        this.urlShortenerService = urlShortenerService;
    }

    @Operation(summary = "Shorten a URL", description = "Creates a new short URL for a given original URL. If the URL has been shortened before, it returns the existing short URL.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully created or retrieved short URL",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = UrlShortenResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input, e.g., malformed or empty URL",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/api/v1/urls") // Use a versioned API path for management endpoints
    public UrlShortenResponse shortenUrl(@Valid @RequestBody UrlShortenRequest request) {
        String shortUrlCode = urlShortenerService.shortenUrl(request.getUrl());

        // Dynamically construct the full short URL from the current request context.
        // This makes the application portable across different environments (dev, staging, prod)
        // without changing configuration.
        String fullShortUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/{shortUrlCode}")
                .buildAndExpand(shortUrlCode)
                .toUriString();
        return new UrlShortenResponse(request.getUrl(), fullShortUrl);
    }

    @Operation(summary = "Redirect to Original URL", description = "Redirects a short URL code to its original long URL using a 301 permanent redirect.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "301", description = "Successfully redirected to the original URL"),
            @ApiResponse(responseCode = "404", description = "Short URL not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{shortUrlCode}")
    public RedirectView redirect(@Parameter(description = "The base62 encoded short code.") @PathVariable String shortUrlCode) {
        log.info("Redirecting short URL code: {}", shortUrlCode);
        String originalUrl = urlShortenerService.getOriginalUrl(shortUrlCode);
        RedirectView redirectView = new RedirectView(originalUrl);
        redirectView.setStatusCode(HttpStatus.MOVED_PERMANENTLY);
        return redirectView;
    }
}
