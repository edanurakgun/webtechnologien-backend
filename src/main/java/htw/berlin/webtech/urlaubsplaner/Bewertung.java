package htw.berlin.webtech.urlaubsplaner;

import jakarta.persistence.Embeddable;

import java.util.Arrays;
import java.util.List;

// Sterne (1 bis 5) je Kategorie, gespeichert in der Tabelle der Reise
@Embeddable
public record Bewertung(Integer essen, Integer sehenswuerdigkeiten, Integer preisLeistung,
                        Integer unterkunft, Integer atmosphaere) {

    List<Integer> werte() {
        return Arrays.asList(essen, sehenswuerdigkeiten, preisLeistung, unterkunft, atmosphaere);
    }
}