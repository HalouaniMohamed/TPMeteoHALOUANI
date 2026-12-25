package com.halouani.weather;

import com.halouani.weather.forecast.ForecastClient;
import com.halouani.weather.geocoding.GeocodingClient;
import com.halouani.weather.geocoding.Location;
import org.springframework.stereotype.Service;

/** Address in, weather report out: find the coordinates, then ask for the forecast there. */
@Service
public class WeatherService {

    private final GeocodingClient geocodingClient;
    private final ForecastClient forecastClient;

    public WeatherService(GeocodingClient geocodingClient, ForecastClient forecastClient) {
        this.geocodingClient = geocodingClient;
        this.forecastClient = forecastClient;
    }

    public WeatherReport reportFor(String address) {
        Location location = geocodingClient.locate(address);
        return new WeatherReport(location, forecastClient.today(location.latitude(), location.longitude()));
    }
}
