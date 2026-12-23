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

    public Travelling save(Travelling travelling) {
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

    // Bei leerem owner gelten Reisen ohne Besitzer als eigene
    private boolean isVisibleFor(Travelling travelling, String owner) {
        String travellingOwner = travelling.getOwner() == null ? "" : travelling.getOwner();
        return travelling.isOeffentlich() || travellingOwner.equals(owner);
    }

}
