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

    // Alle Reisen, die diese Person sehen darf: ihre eigenen und alle öffentlichen.
    // Bei leerem owner gelten Reisen ohne Besitzer als eigene.
    public List<Travelling> getAllVisibleFor(String owner) {
        List<Travelling> travellings = new ArrayList<Travelling>();
        for (Travelling travelling : repo.findAll()) {
            String travellingOwner = travelling.getOwner() == null ? "" : travelling.getOwner();
            if (travelling.isOeffentlich() || travellingOwner.equals(owner)) travellings.add(travelling);
        }
        return travellings;
    }

}
