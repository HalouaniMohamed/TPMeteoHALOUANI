package com.halouani.weather;

import com.halouani.weather.forecast.Forecast;
import com.halouani.weather.geocoding.Location;

public record WeatherReport(Location location, Forecast forecast) {
}
