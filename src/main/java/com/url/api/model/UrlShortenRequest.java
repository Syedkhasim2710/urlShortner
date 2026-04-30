package com.url.api.model;

import com.url.api.validation.ValidUrl;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class UrlShortenRequest {
    @NotBlank(message = "URL cannot be empty.")
    @Length(max = 2048, message = "URL length cannot exceed 2048 characters.")
    @ValidUrl
    private String url;
}
