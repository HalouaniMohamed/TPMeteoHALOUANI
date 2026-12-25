package com.halouani.weather.geocoding;

import com.halouani.weather.ExternalServiceException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.test.web.client.MockRestServiceServer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@RestClientTest(components = GeocodingClient.class, properties = "geocoding.base-url=http://geocoding.test")
class GeocodingClientTests {

    @Autowired
    private GeocodingClient client;

    @Autowired
    private MockRestServiceServer server;

    @Test
    void readsTheCoordinatesInTheRightOrder() {
        server.expect(requestTo("http://geocoding.test/search?q=Le%20Mans%20%26%20co&limit=1"))
                .andRespond(withSuccess("""
                        {"type": "FeatureCollection", "features": [{
                            "geometry": {"type": "Point", "coordinates": [0.2, 48.0]},
                            "properties": {"label": "Le Mans", "score": 0.9}}]}""", APPLICATION_JSON));

        assertThat(client.locate("Le Mans & co")).isEqualTo(new Location("Le Mans", 48.0, 0.2));
    }

    @Test
    void refusesAnUnknownAddress() {
        server.expect(requestTo("http://geocoding.test/search?q=nowhere&limit=1"))
                .andRespond(withSuccess("{\"features\": []}", APPLICATION_JSON));

        assertThatThrownBy(() -> client.locate("nowhere")).isInstanceOf(AddressNotFoundException.class);
    }

    @Test
    void treatsATextThatTheApiRefusesAsAnUnknownAddress() {
        server.expect(requestTo("http://geocoding.test/search?q=a&limit=1")).andRespond(withBadRequest());

        assertThatThrownBy(() -> client.locate("a")).isInstanceOf(AddressNotFoundException.class);
    }

    @Test
    void reportsAnApiFailure() {
        server.expect(requestTo("http://geocoding.test/search?q=Paris&limit=1")).andRespond(withServerError());

        assertThatThrownBy(() -> client.locate("Paris")).isInstanceOf(ExternalServiceException.class);
    }
}
