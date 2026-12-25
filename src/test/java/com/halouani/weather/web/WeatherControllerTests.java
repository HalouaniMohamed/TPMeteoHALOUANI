package com.halouani.weather.web;

import com.halouani.weather.ExternalServiceException;
import com.halouani.weather.WeatherReport;
import com.halouani.weather.WeatherService;
import com.halouani.weather.forecast.Forecast;
import com.halouani.weather.geocoding.AddressNotFoundException;
import com.halouani.weather.geocoding.Location;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WeatherController.class)
class WeatherControllerTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private WeatherService weatherService;

    @Test
    void showsTheReport() throws Exception {
        given(weatherService.reportFor("Le Mans")).willReturn(new WeatherReport(
                new Location("Le Mans", 48.0, 0.2),
                new Forecast(LocalDate.of(2026, 12, 25), 3, 9, 15, 40, 10, 2)));

        mvc.perform(get("/weather").param("address", " Le Mans "))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Friday 25 December 2026")))
                .andExpect(content().string(containsString("9 °C")))
                .andExpect(content().string(containsString("40 %")));
    }

    @Test
    void sendsABlankAddressBackToTheForm() throws Exception {
        mvc.perform(get("/weather").param("address", "  ")).andExpect(redirectedUrl("/"));

        verifyNoInteractions(weatherService);
    }

    @Test
    void answers404ForAnUnknownAddressAndEscapesIt() throws Exception {
        given(weatherService.reportFor("<b>x")).willThrow(new AddressNotFoundException("<b>x"));

        mvc.perform(get("/weather").param("address", "<b>x"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("No address found")))
                .andExpect(content().string(not(containsString("<b>x"))));
    }

    @Test
    void answers502WhenAnExternalApiFails() throws Exception {
        given(weatherService.reportFor("Paris")).willThrow(new ExternalServiceException("The weather service failed"));

        mvc.perform(get("/weather").param("address", "Paris"))
                .andExpect(status().isBadGateway())
                .andExpect(content().string(containsString("Please try again later")));
    }
}
