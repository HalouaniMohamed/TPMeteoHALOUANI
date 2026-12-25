package com.halouani.weather.geocoding;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("geocoding")
public record GeocodingProperties(@NotBlank String baseUrl) {
}
