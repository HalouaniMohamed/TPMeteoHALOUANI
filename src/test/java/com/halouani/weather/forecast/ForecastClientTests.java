package com.halouani.weather.forecast;

import com.halouani.weather.ExternalServiceException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.test.web.client.MockRestServiceServer;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withUnauthorizedRequest;

@RestClientTest(components = ForecastClient.class,
        properties = {"forecast.base-url=http://forecast.test", "forecast.token=test-token"})
class ForecastClientTests {

    private static final String URL = "http://forecast.test/forecast/daily/0?latlng=48.0,0.2";

    @Autowired
    private ForecastClient client;

    @Autowired
    private MockRestServiceServer server;

    @Test
    void sendsTheTokenInAHeaderAndReadsTheForecast() {
        server.expect(requestTo(URL))
                .andExpect(header("Authorization", "Bearer test-token"))
                .andRespond(withSuccess("""
                        {"city": {"name": "Le Mans"}, "forecast": {
                            "datetime": "2026-12-25T00:00:00+0100", "tmin": -3, "tmax": 9, "wind10m": 15,
                            "probarain": 40, "probafog": 10, "sun_hours": 2, "weather": 4}}""", APPLICATION_JSON));

        assertThat(client.today(48.0, 0.2))
                .isEqualTo(new Forecast(LocalDate.of(2026, 12, 25), -3, 9, 15, 40, 10, 2));
    }

    @Test
    void reportsARefusedTokenWithoutShowingIt() {
        server.expect(requestTo(URL)).andRespond(withUnauthorizedRequest());

        assertThatThrownBy(() -> client.today(48.0, 0.2))
                .isInstanceOf(ExternalServiceException.class)
                .hasStackTraceContaining("401")
                .satisfies(e -> assertThat(e.getCause().getMessage()).doesNotContain("test-token"));
    }

    @Test
    void neverPrintsTheToken() {
        assertThat(new ForecastProperties("http://forecast.test", "secret")).asString().doesNotContain("secret");
    }
}
