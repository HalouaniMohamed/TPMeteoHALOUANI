package com.halouani.weather.controller;

import com.halouani.weather.model.Etalab;
import com.halouani.weather.model.Feature;
import com.halouani.weather.model.MeteoConcept;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;

@Controller
public class MeteoController {
    @Autowired
    RestTemplate resttemplate;
    @Value("${meteo.api.token}")
    private String apiToken;

    @GetMapping("/meteo")
    public String meteoGet() {
        return "meteo";
    }

    @PostMapping("/meteo")
    public String meteoPost(
            @RequestParam(name = "address", required = true) String address,
            Model model
    ) {
        if (address.isEmpty())
            return "address";
        Etalab etalabAPIAddress = resttemplate.getForObject("https://api-adresse.data.gouv.fr/search/?q={address}&limit=1", Etalab.class, address);
        if (etalabAPIAddress == null || etalabAPIAddress.features.isEmpty()) {
            model.addAttribute("error", "No address found for \"" + address + "\"");
            return "address";
        }

        Feature feature = etalabAPIAddress.features.get(0);
        float Lat = feature.getGeometry().getCoordinates().get(1);
        float Lon = feature.getGeometry().getCoordinates().get(0);

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

        HttpEntity<String> requestEntity = new HttpEntity<>(headers);

        String meteo_url = "https://api.meteo-concept.com/api/forecast/daily/0?token=" + apiToken + "&latlng=" + Lat + "," + Lon;

        ResponseEntity<MeteoConcept> response = resttemplate.exchange(meteo_url, HttpMethod.GET, requestEntity, MeteoConcept.class);

        model.addAttribute("Long", Lon);
        model.addAttribute("Lat", Lat);
        model.addAttribute("Address", address);
        model.addAttribute("Alt", response.getBody().getCity().get("altitude"));
        model.addAttribute("Country", response.getBody().getCity().get("country"));
        model.addAttribute("City", response.getBody().getCity().get("city"));

        model.addAttribute("datetime", response.getBody().getForecast().get("datetime"));
        model.addAttribute("fog_Prob", response.getBody().getForecast().get("probafog") + "%");
        model.addAttribute("Wind_Speed", response.getBody().getForecast().get("wind10m") + " km/h");
        model.addAttribute("rain_Prob", response.getBody().getForecast().get("probarain") + " %");
        model.addAttribute("minimum_Temperature", response.getBody().getForecast().get("tmin") + " °C");
        model.addAttribute("maximum_Temperature", response.getBody().getForecast().get("tmax") + " °C");
        model.addAttribute("Sun", response.getBody().getForecast().get("sun_hours") + " heures");

        return "meteo";
    }
}
