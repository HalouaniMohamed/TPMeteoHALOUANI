package com.halouani.weather.forecast;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.halouani.weather.ExternalServiceException;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;

/** Reads the forecast of the day from the Météo-Concept API. */
@Component
@EnableConfigurationProperties(ForecastProperties.class)
public class ForecastClient {

    private final RestClient restClient;

    public ForecastClient(RestClient.Builder builder, ForecastProperties properties) {
        this.restClient = builder
                .baseUrl(properties.baseUrl())
                // In a header and not in the URL, because URLs end up in logs and error messages.
                .defaultHeaders(headers -> headers.setBearerAuth(properties.token()))
                .build();
    }

    /** Cached, because the free plan allows only 500 calls a day. */
    @Cacheable("forecasts")
    public Forecast today(double latitude, double longitude) {
        DailyResponse response = call(latitude, longitude);
        if (response == null || response.forecast() == null) {
            throw new ExternalServiceException("The weather service sent an empty answer");
        }
        Day day = response.forecast();
        return new Forecast(
                // "2026-12-25T01:00:00+0100": the first 10 characters are the local date in France.
                LocalDate.parse(day.datetime().substring(0, 10)),
                day.tmin(), day.tmax(), day.wind10m(), day.probarain(), day.probafog(), day.sunHours());
    }

    private DailyResponse call(double latitude, double longitude) {
        try {
            return restClient.get()
                    .uri("/forecast/daily/0?latlng={latitude},{longitude}", latitude, longitude)
                    .retrieve()
                    .body(DailyResponse.class);
        } catch (RestClientException e) {
            throw new ExternalServiceException("The weather service did not answer correctly", e);
        }
    }

    // Only the parts of the JSON answer that we use.
    record DailyResponse(Day forecast) {
    }

    record Day(String datetime, int tmin, int tmax, int wind10m, int probarain, int probafog,
               @JsonProperty("sun_hours") int sunHours) {
    }
}
