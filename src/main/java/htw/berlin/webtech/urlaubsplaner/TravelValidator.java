package htw.berlin.webtech.urlaubsplaner;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

// Prüft die Eingaben einer Reise. Bei einem Fehler antwortet das Backend mit 400 Bad Request.
final class TravelValidator {

    // STRICT lehnt Tage ab, die es nicht gibt (z. B. 31.02.2026)
    private static final DateTimeFormatter DATUM =
            DateTimeFormatter.ofPattern("d.M.uuuu").withResolverStyle(ResolverStyle.STRICT);

    private TravelValidator() {}

    static void validate(Travelling travelling) {
        if (travelling.getZiel() == null || travelling.getZiel().isBlank()) {
            throw badRequest("Ziel fehlt");
        }
        LocalDate start = parse(travelling.getStartDatum());
        LocalDate ende = parse(travelling.getEndDatum());
        if (ende.isBefore(start)) {
            throw badRequest("Das Ende liegt vor dem Start");
        }
    }
    static void validate(Bewertung bewertung) {
        for (Integer sterne : bewertung.werte()) {
            if (sterne == null || sterne < 1 || sterne > 5) {
                throw badRequest("Jede Kategorie braucht 1 bis 5 Sterne");
            }
        }
    }
    private static LocalDate parse(String datum) {
        if (datum == null) throw badRequest("Datum fehlt");
        try {
            return LocalDate.parse(datum.trim(), DATUM);
        } catch (DateTimeParseException e) {
            throw badRequest("Ungültiges Datum");
        }
    }

    private static ResponseStatusException badRequest(String grund) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, grund);
    }
}