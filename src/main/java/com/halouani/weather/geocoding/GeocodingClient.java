package com.halouani.weather.geocoding;

import com.halouani.weather.ExternalServiceException;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

/** Turns an address into coordinates with the French government's geocoding API (IGN Géoplateforme). */
@Component
@EnableConfigurationProperties(GeocodingProperties.class)
public class GeocodingClient {

    private final RestClient restClient;

    public GeocodingClient(RestClient.Builder builder, GeocodingProperties properties) {
        this.restClient = builder.baseUrl(properties.baseUrl()).build();
    }

    @Cacheable("locations")
    public Location locate(String address) {
        SearchResponse response = search(address);
        if (response == null || response.features() == null || response.features().isEmpty()) {
            throw new AddressNotFoundException(address);
        }
        Feature best = response.features().get(0);
        // GeoJSON gives the longitude first, then the latitude.
        List<Double> coordinates = best.geometry().coordinates();
        return new Location(best.properties().label(), coordinates.get(1), coordinates.get(0));
    }

    private SearchResponse search(String address) {
        try {
            return restClient.get()
                    .uri("/search?q={address}&limit=1", address)
                    .retrieve()
                    .body(SearchResponse.class);
        } catch (HttpClientErrorException.BadRequest e) {
            // The API answers 400 when the text cannot be an address, for example when it is too short.
            throw new AddressNotFoundException(address);
        } catch (RestClientException e) {
            throw new ExternalServiceException("The address service did not answer correctly", e);
        }
    }

    // Only the parts of the JSON answer that we use.
    record SearchResponse(List<Feature> features) {
    }

    record Feature(Geometry geometry, Properties properties) {
    }

    record Geometry(List<Double> coordinates) {
    }

    record Properties(String label) {
    }
}
