package com.halouani.weather.forecast;

import java.time.LocalDate;

public record Forecast(
        LocalDate date,
        int minTemperature,
        int maxTemperature,
        int windSpeed,
        int rainProbability,
        int fogProbability,
        int sunHours) {
}
