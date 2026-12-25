package com.halouani.weather.geocoding;

public class AddressNotFoundException extends RuntimeException {

    public AddressNotFoundException(String address) {
        super("No address found for \"" + address + "\"");
    }
}
