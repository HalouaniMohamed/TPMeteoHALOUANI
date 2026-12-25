package com.halouani.weather;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Runs the whole application against a small local HTTP server that plays the two external APIs. */
@SpringBootTest(properties = {"forecast.token=test-token", "spring.http.clients.read-timeout=300ms"})
@AutoConfigureMockMvc
class WeatherApplicationTests {

    private static final AtomicInteger forecastCalls = new AtomicInteger();
    private static HttpServer apis;

    @Autowired
    private MockMvc mvc;

    @DynamicPropertySource
    static void startFakeApis(DynamicPropertyRegistry registry) throws IOException {
        apis = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        apis.setExecutor(Executors.newCachedThreadPool());
        apis.createContext("/search", exchange -> {
            if (exchange.getRequestURI().getQuery().contains("slow")) {
                pause();
            }
            answer(exchange, """
                    {"features": [{"geometry": {"coordinates": [0.2, 48.0]}, "properties": {"label": "Le Mans"}}]}""");
        });
        apis.createContext("/forecast/daily/0", exchange -> {
            forecastCalls.incrementAndGet();
            answer(exchange, """
                    {"forecast": {"datetime": "2026-12-25T01:00:00+0100", "tmin": 3, "tmax": 9, "wind10m": 15,
                     "probarain": 40, "probafog": 10, "sun_hours": 2}}""");
        });
        apis.start();
        String url = "http://localhost:" + apis.getAddress().getPort();
        registry.add("geocoding.base-url", () -> url);
        registry.add("forecast.base-url", () -> url);
    }

    @AfterAll
    static void stopFakeApis() {
        apis.stop(0);
    }

    @Test
    void askingTwiceCallsTheWeatherApiOnce() throws Exception {
        for (int i = 0; i < 2; i++) {
            mvc.perform(get("/weather").param("address", "Le Mans"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("9 °C")));
        }

        assertThat(forecastCalls).hasValue(1);
    }

    @Test
    void givesUpWhenAnApiIsTooSlow() throws Exception {
        mvc.perform(get("/weather").param("address", "slow"))
                .andExpect(status().isBadGateway())
                .andExpect(content().string(containsString("The address service did not answer correctly")));
    }

    @Test
    void servesTheStylesheetAndTheHealthCheck() throws Exception {
        mvc.perform(get("/webjars/bootstrap/css/bootstrap.min.css")).andExpect(status().isOk());
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    private static void answer(HttpExchange exchange, String json) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, body.length);
        try (exchange) {
            exchange.getResponseBody().write(body);
        }
    }

    private static void pause() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
