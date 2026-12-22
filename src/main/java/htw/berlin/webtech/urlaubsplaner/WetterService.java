package htw.berlin.webtech.urlaubsplaner;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class WetterService {

    @Autowired
    OpenMeteoClient client;

    // 404, wenn es den Ort nicht gibt
    public Wetter getWetter(String ort) {
        OpenMeteoClient.Ort gefunden = client.findeOrt(ort)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ort nicht gefunden"));
        OpenMeteoClient.Aktuell aktuell = client.aktuellesWetter(gefunden.latitude(), gefunden.longitude());
        return new Wetter(gefunden.name(), aktuell.temperatur(), beschreibung(aktuell.wetterCode()));
    }

    // Wettercodes laut Open-Meteo-Doku (WMO-Codes) in Text übersetzen
    static String beschreibung(int code) {
        if (code == 0) return "klar";
        if (code <= 3) return "bewölkt";
        if (code == 45 || code == 48) return "Nebel";
        if (code >= 51 && code <= 67) return "Regen";
        if (code >= 71 && code <= 77) return "Schnee";
        if (code >= 80 && code <= 82) return "Regenschauer";
        if (code == 85 || code == 86) return "Schneeschauer";
        if (code >= 95) return "Gewitter";
        return "unbekannt";
    }
}