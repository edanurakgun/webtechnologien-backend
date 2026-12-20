package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TravelService {
    @Autowired
    TravelRepository repo;

    public Travelling save(Travelling travelling) {
        return repo.save(travelling);
    }

    public Travelling get(Long id) {
        return repo.findById(id).orElseThrow(RuntimeException::new);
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
