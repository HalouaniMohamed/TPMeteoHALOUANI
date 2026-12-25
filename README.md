# Weather by address

[![CI](../../actions/workflows/ci.yml/badge.svg)](../../actions/workflows/ci.yml)

A web page that shows the weather forecast of the day for a French address. It shows how a Spring Boot application can depend on two external APIs and still behave well when they are slow, down, or limited.

```mermaid
flowchart LR
    B[Browser] --> C[WeatherController]
    C --> S[WeatherService]
    S --> G[GeocodingClient] --> IGN[(IGN geocoding API)]
    S --> F[ForecastClient] --> MC[(Météo-Concept API)]
```

## Run it

You need Java 17 or later, and a free [Météo-Concept](https://api.meteo-concept.com/) token.

```bash
export METEO_API_TOKEN=your-token
./mvnw spring-boot:run
```

Or with Docker:

```bash
docker build -t weather .
docker run --rm -p 8081:8081 -e METEO_API_TOKEN=your-token weather
```

Then open http://localhost:8081.

## Test it

```bash
./mvnw test
```

The tests replace the two APIs with fake ones, so they need no token. CI runs the tests, builds the image, starts it and checks its health.

## How it works

1. `GeocodingClient` turns the address into a latitude and a longitude.
2. `ForecastClient` asks for the forecast at this point.
3. The page shows the address that was really found, so a wrong match is visible.

Technical choices:

- **Cache of 30 minutes** (Caffeine): the free weather plan allows 500 calls a day.
- **Timeouts** of 2 s to connect and 5 s to read: a slow API must not block the application.
- **Clear errors**: 404 for an unknown address, 502 when an external API fails.
- **Token in a header**, not in the URL, because URLs end up in logs. Without a token, the application refuses to start and says why.
- **Docker image in two stages**, run without root rights, with the libraries in their own layer. A code change sends about 100 KB, not 29 MB.
- **Health check** at `/actuator/health`, ready for Kubernetes probes.

## Limits

- The cache is in memory: each copy of the application has its own.
- There is no retry when an API fails.
- Only the forecast of the day, only for addresses in France.
- The automatic tests do not call the real APIs, so they do not see a change made by the providers.

## Credits

A course project from ENSIM (Le Mans), 2025, reworked in December 2026 with the help of Claude.
