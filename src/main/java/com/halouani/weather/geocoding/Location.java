package com.halouani.weather.geocoding;

/** The place that the address API found. The label is its full, official address. */
public record Location(String label, double latitude, double longitude) {
}
