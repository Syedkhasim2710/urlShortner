package com.url.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
public class UrlMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 2048)
    private String originalUrl;

    @Column(unique = true, length = 10) // Can be null initially, but unique once set
    private String shortUrl;

    private LocalDateTime createdAt = LocalDateTime.now();

    public UrlMapping(String originalUrl) {
        this.originalUrl = originalUrl;
    }
}
