package htw.berlin.webtech.urlaubsplaner;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@RestController
public class TravelController {

    @Autowired
    TravelService service;

    Logger logger = LoggerFactory.getLogger(TravelController.class);

    // Kurze Statusmeldung, z. B. um zu prüfen, ob das Backend läuft
    @GetMapping("/")
    public String index() {
        return "Urlaubsplaner-Backend ist bereit";
    }

    @PostMapping("/travellings")
    public Travelling createTravelling(@RequestBody Travelling travelling) {
        return service.save(travelling);
    }

    // 404 Not Found, wenn es die Reise nicht gibt oder sie privat ist und jemand anderem gehört;
    // 400 Bad Request, wenn die id keine Zahl ist
    @GetMapping("/travellings/{id}")
    public Travelling getTravelling(@PathVariable Long id,
                                    @RequestParam(value = "owner", defaultValue = "") String owner) {
        logger.info("GET request on route travellings with {}", id);
        return service.getVisibleFor(id, owner);
    }

    @GetMapping("/travellings")
    public List<Travelling> getAllTravellings(@RequestParam("owner") String owner) {
        return service.getAllVisibleFor(owner);
    }
    // 400 bei ungültigen Eingaben, 403 bei Reisen von anderen, 404, wenn es die Reise nicht gibt
    @PutMapping("/travellings/{id}")
    public Travelling updateTravelling(@PathVariable Long id,
                                       @RequestParam(value = "owner", defaultValue = "") String owner,
                                       @RequestBody Travelling travelling) {
        logger.info("PUT request on route travellings with {}", id);
        return service.update(id, owner, travelling);
    }
    // 400 bei ungültigen Sternen oder geplanten Reisen, 403 bei Reisen von anderen
    @PutMapping("/travellings/{id}/bewertung")
    public Travelling rateTravelling(@PathVariable Long id,
                                     @RequestParam(value = "owner", defaultValue = "") String owner,
                                     @RequestBody Bewertung bewertung) {
        logger.info("PUT request on route bewertung with {}", id);
        return service.bewerten(id, owner, bewertung);
    }
    // 204 No Content bei Erfolg, 404 Not Found, wenn die Reise nicht existiert
    @DeleteMapping("/travellings/{id}")
    public ResponseEntity<Void> deleteTravelling(@PathVariable Long id) {
        logger.info("DELETE request on route travellings with {}", id);
        return service.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

}
