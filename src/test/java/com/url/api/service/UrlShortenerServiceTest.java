package com.url.api.service;

import com.url.api.model.UrlMapping;
import com.url.api.repository.UrlMappingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UrlShortenerServiceTest {
    @Mock
    private UrlMappingRepository urlMappingRepository;

    @InjectMocks
    private UrlShortenerService urlShortenerService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testShortenUrl_NewUrl() {
        String originalUrl = "https://google.com";
        UrlMapping mapping = new UrlMapping(originalUrl);
        mapping.setId(123L);
        when(urlMappingRepository.findByOriginalUrl(originalUrl)).thenReturn(Optional.empty());
        when(urlMappingRepository.saveAndFlush(any(UrlMapping.class))).thenReturn(mapping);
        when(urlMappingRepository.save(any(UrlMapping.class))).thenReturn(mapping);

        String shortCode = urlShortenerService.shortenUrl(originalUrl);
        assertNotNull(shortCode);
    }

    @Test
    void testShortenUrl_ExistingUrl() {
        String originalUrl = "https://google.com";
        UrlMapping mapping = new UrlMapping(originalUrl);
        mapping.setShortUrl("abc123");
        when(urlMappingRepository.findByOriginalUrl(originalUrl)).thenReturn(Optional.of(mapping));

        String shortCode = urlShortenerService.shortenUrl(originalUrl);
        assertEquals("abc123", shortCode);
    }

    @Test
    void testShortenUrl_RaceCondition() {
        String originalUrl = "https://google.com";
        UrlMapping mappingWithShortCode = new UrlMapping(originalUrl);
        mappingWithShortCode.setShortUrl("abc123");
        // First call: not found, Second call: found after race with short code
        when(urlMappingRepository.findByOriginalUrl(originalUrl))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(mappingWithShortCode));
        when(urlMappingRepository.saveAndFlush(any(UrlMapping.class)))
                .thenThrow(new DataIntegrityViolationException("Race condition"));

        String shortCode = urlShortenerService.shortenUrl(originalUrl);
        assertEquals("abc123", shortCode);
    }

    @Test
    void testGetOriginalUrl_Found() {
        String shortUrlCode = "abc123";
        UrlMapping mapping = new UrlMapping("https://google.com");
        mapping.setId(123L);
        when(urlMappingRepository.findById(anyLong())).thenReturn(Optional.of(mapping));

        String originalUrl = urlShortenerService.getOriginalUrl(shortUrlCode);
        assertEquals("https://google.com", originalUrl);
    }

    @Test
    void testGetOriginalUrl_NotFound() {
        String shortUrlCode = "abc123";
        when(urlMappingRepository.findById(anyLong())).thenReturn(Optional.empty());
        assertThrows(Exception.class, () -> urlShortenerService.getOriginalUrl(shortUrlCode));
    }
}

