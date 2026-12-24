package com.halouani.weather;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "meteo.api.token=test-token")
@AutoConfigureMockMvc
class MeteoControllerTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private RestTemplate restTemplate;

    private MockRestServiceServer server;

    @BeforeEach
    void setUp() {
        server = MockRestServiceServer.createServer(restTemplate);
    }

    @Test
    void showsTheForecastOfAnAddress() throws Exception {
        server.expect(requestTo("https://api-adresse.data.gouv.fr/search/?q=Le%20Mans&limit=1"))
                .andRespond(withSuccess("{\"features\":[{\"geometry\":{\"coordinates\":[0.2,48.0]}}]}", APPLICATION_JSON));
        server.expect(requestTo(startsWith("https://api.meteo-concept.com/api/forecast/daily/0?token=test-token&latlng=48.0,0.2")))
                .andRespond(withSuccess("{\"city\":{\"country\":\"FR\"},\"forecast\":{\"tmin\":\"3\",\"tmax\":\"9\"}}", APPLICATION_JSON));

        mvc.perform(post("/meteo").param("address", "Le Mans"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("9 °C")));
        server.verify();
    }

    @Test
    void showsAMessageWhenTheAddressIsUnknown() throws Exception {
        server.expect(requestTo(startsWith("https://api-adresse.data.gouv.fr/")))
                .andRespond(withSuccess("{\"features\":[]}", APPLICATION_JSON));

        mvc.perform(post("/meteo").param("address", "nowhere"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No address found")));
    }
}
