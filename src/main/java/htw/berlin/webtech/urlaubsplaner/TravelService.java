package htw.berlin.webtech.urlaubsplaner;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class TravelService {
    @Autowired
    TravelRepository repo;

    // Speichert eine neue Reise. Ohne id, damit niemand so eine bestehende Reise überschreibt.
    public Travelling save(Travelling travelling) {
        TravelValidator.validate(travelling);
        travelling.setId(null);
        travelling.setBewertung(null);
        return repo.save(travelling);
    }

    // Ändert eine Reise. 404, wenn man sie nicht sehen darf; 403, wenn sie jemand anderem gehört.
    // Besitzer und Name bleiben immer gleich.
    public Travelling update(Long id, String owner, Travelling neu) {
        Travelling travelling = getVisibleFor(id, owner);
        if (!isOwn(travelling, owner)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Nur eigene Reisen können bearbeitet werden");
        }
        TravelValidator.validate(neu);

        travelling.setZiel(neu.getZiel());
        travelling.setStartDatum(neu.getStartDatum());
        travelling.setEndDatum(neu.getEndDatum());
        travelling.setStatus(neu.isStatus());
        travelling.setOeffentlich(neu.isOeffentlich());
        return repo.save(travelling);
    }
    // Bewertet eine eigene Reise. 400, wenn sie noch nicht erledigt ist.
    public Travelling bewerten(Long id, String owner, Bewertung bewertung) {
        Travelling travelling = getVisibleFor(id, owner);
        if (!isOwn(travelling, owner)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Nur eigene Reisen können bewertet werden");
        }
        if (!travelling.isStatus()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Die Reise ist noch nicht erledigt");
        }
        TravelValidator.validate(bewertung);

        travelling.setBewertung(bewertung);
        return repo.save(travelling);
    }
    // 404 Not Found, wenn es die Reise nicht gibt (statt eines Serverfehlers 500)
    public Travelling get(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reise nicht gefunden"));
    }
    // Gibt false zurück, wenn es keine Reise mit dieser id gibt
    public boolean delete(Long id) {
        if (!repo.existsById(id)) return false;
        repo.deleteById(id);
        return true;
    }

    // Eine einzelne Reise, aber nur, wenn die Person sie sehen darf.
    // Sonst ebenfalls 404, damit niemand erfährt, dass es die private Reise gibt.
    public Travelling getVisibleFor(Long id, String owner) {
        Travelling travelling = get(id);
        if (!isVisibleFor(travelling, owner)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reise nicht gefunden");
        }
        return travelling;
    }

    // Alle Reisen, die diese Person sehen darf: ihre eigenen und alle öffentlichen.
    public List<Travelling> getAllVisibleFor(String owner) {
        List<Travelling> travellings = new ArrayList<Travelling>();
        for (Travelling travelling : repo.findAll()) {
            if (isVisibleFor(travelling, owner)) travellings.add(travelling);
        }
        return travellings;
    }

    private boolean isVisibleFor(Travelling travelling, String owner) {
        return travelling.isOeffentlich() || isOwn(travelling, owner);
    }

    // Bei leerem owner gelten Reisen ohne Besitzer als eigene
    private boolean isOwn(Travelling travelling, String owner) {
        String travellingOwner = travelling.getOwner() == null ? "" : travelling.getOwner();
        return travellingOwner.equals(owner);
    }

}
