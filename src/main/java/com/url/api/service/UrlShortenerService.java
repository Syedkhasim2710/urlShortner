package com.url.api.service;

import com.url.api.exception.UrlNotFoundException;
import com.url.api.model.UrlMapping;
import com.url.api.repository.UrlMappingRepository;
import com.url.api.util.Base62;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
public class UrlShortenerService {

    private final UrlMappingRepository urlMappingRepository;

    public UrlShortenerService(UrlMappingRepository urlMappingRepository) {
        this.urlMappingRepository = urlMappingRepository;
    }



    @Transactional
    public String shortenUrl(String originalUrl) {
        // 1. Check if the URL has already been shortened to avoid unnecessary database writes.
        Optional<UrlMapping> existingMapping = urlMappingRepository.findByOriginalUrl(originalUrl);
        if (existingMapping.isPresent() && existingMapping.get().getShortUrl() != null) {
            return existingMapping.get().getShortUrl();
        }

        try {
            // 2. If not, save a new entity to generate its unique ID.
            UrlMapping newMapping = urlMappingRepository.saveAndFlush(new UrlMapping(originalUrl));

            // 3. Encode the newly generated ID into a base62 string using the library.
            String shortCode = Base62.encode(newMapping.getId());
            // 4. Set the short code on the entity and save again (this performs an UPDATE).
            newMapping.setShortUrl(shortCode);
            urlMappingRepository.save(newMapping);

            return shortCode;
        } catch (DataIntegrityViolationException e) {
            // This handles the race condition where another thread inserted the same URL
            // between our initial check and our save. We can now safely re-query.
            log.warn("Race condition detected for URL: {}. Re-querying for existing short code.", originalUrl);
            return urlMappingRepository.findByOriginalUrl(originalUrl)
                    .map(UrlMapping::getShortUrl)
                    .orElseThrow(() -> new IllegalStateException("Could not find URL after race condition: " + originalUrl));
        }
    }

    @Cacheable(value = "urls", key = "#shortUrlCode")
    @Transactional(readOnly = true)
    public String getOriginalUrl(String shortUrlCode) {
        try {
            log.debug("Cache miss for shortUrlCode: {}. Querying database.", shortUrlCode);
            long id = Base62.decode(shortUrlCode);
            return urlMappingRepository.findById(id)
                    .map(UrlMapping::getOriginalUrl)
                    .orElseThrow(() -> new UrlNotFoundException(shortUrlCode));
        } catch (IllegalArgumentException ex) {
            // This catches invalid characters in the shortUrlCode from Base62.decode,
            // preventing invalid queries to the database.
            throw new UrlNotFoundException(shortUrlCode);
        }
    }
}
