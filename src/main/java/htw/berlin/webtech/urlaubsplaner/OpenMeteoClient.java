package htw.berlin.webtech.urlaubsplaner;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

// Spricht mit der externen Open-Meteo-API (kostenlos, kein API-Key nötig)
@Component
public class OpenMeteoClient {

    private final RestClient restClient = RestClient.create();

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Ort(String name, double latitude, double longitude) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Aktuell(@JsonProperty("temperature_2m") double temperatur,
                          @JsonProperty("weather_code") int wetterCode) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record GeoAntwort(List<Ort> results) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record WetterAntwort(Aktuell current) {}

    // Stadtname -> Koordinaten (leer, wenn die Stadt nicht gefunden wird)
    public Optional<Ort> findeOrt(String name) {
        GeoAntwort antwort = restClient.get()
                .uri("https://geocoding-api.open-meteo.com/v1/search?name={name}&count=1&language=de", name)
                .retrieve()
                .body(GeoAntwort.class);
        if (antwort == null || antwort.results() == null || antwort.results().isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(antwort.results().getFirst());
    }

    // Koordinaten -> aktuelles Wetter
    public Aktuell aktuellesWetter(double latitude, double longitude) {
        WetterAntwort antwort = restClient.get()
                .uri("https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}&current=temperature_2m,weather_code&timezone=auto",
                        latitude, longitude)
                .retrieve()
                .body(WetterAntwort.class);
        if (antwort == null || antwort.current() == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Wetterdienst nicht erreichbar");
        }
        return antwort.current();
    }
}