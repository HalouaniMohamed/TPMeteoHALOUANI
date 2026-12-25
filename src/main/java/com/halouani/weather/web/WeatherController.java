package com.halouani.weather.web;

import com.halouani.weather.ExternalServiceException;
import com.halouani.weather.WeatherService;
import com.halouani.weather.geocoding.AddressNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

@Controller
public class WeatherController {

    private static final Logger log = LoggerFactory.getLogger(WeatherController.class);

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/")
    public String searchPage() {
        return "search";
    }

    @GetMapping("/weather")
    public String weather(@RequestParam(defaultValue = "") String address, Model model) {
        if (address.isBlank()) {
            return "redirect:/";
        }
        model.addAttribute("report", weatherService.reportFor(address.strip()));
        return "weather";
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String addressNotFound(AddressNotFoundException e, Model model) {
        model.addAttribute("error", e.getMessage());
        return "search";
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public String externalServiceFailed(ExternalServiceException e, Model model) {
        log.error("External API call failed", e);
        model.addAttribute("error", e.getMessage() + ". Please try again later.");
        return "search";
    }
}
