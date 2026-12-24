# Weather by address

A web page that shows the weather forecast of the day for any French address. Built with Java, Spring Boot, Thymeleaf and Bootstrap.

## How it works

1. The user enters an address.
2. The application asks the [French address API](https://adresse.data.gouv.fr/) for its latitude and longitude.
3. It sends these coordinates to the [Météo-Concept API](https://api.meteo-concept.com/).
4. The page shows the temperature, the wind, the rain and fog risk, and the hours of sun.

## Run it

You need Java 17 and a free Météo-Concept token.

```bash
export METEO_API_TOKEN=your-token
./mvnw spring-boot:run
```

Then open http://localhost:8081/address.

## Test it

```bash
./mvnw test
```

The tests replace the two external APIs with fake answers, so they need no token and no network.

A course project from ENSIM (Le Mans), 2025.
