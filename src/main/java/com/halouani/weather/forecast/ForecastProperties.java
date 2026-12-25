package com.halouani.weather.forecast;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("forecast")
public record ForecastProperties(
        @NotBlank String baseUrl,
        @NotBlank(message = "is missing: set the METEO_API_TOKEN environment variable") String token) {

    /** A record prints all its fields by default. This one must never print the token. */
    @Override
    public String toString() {
        return "ForecastProperties[baseUrl=" + baseUrl + ", token=***]";
    }
}
