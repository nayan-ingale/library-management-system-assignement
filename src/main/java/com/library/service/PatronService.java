package com.library.service;

import com.library.entity.Patron;
import com.library.exception.PatronNotFoundException;
import com.library.util.LoggerUtil;

import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PatronService {

    private static final Logger logger = LoggerUtil.getLogger(PatronService.class);

    private final Map<String, Patron> patrons; // Keyed by patronId

    public PatronService() {
        this.patrons = new HashMap<>();
    }

    public void addPatron(Patron patron) {
        if (patron == null) {
            throw new IllegalArgumentException("Patron must not be null.");
        }
        if (patrons.containsKey(patron.getId())) {
            throw new IllegalArgumentException("A patron with this ID already exists.");
        }
        patrons.put(patron.getId(), patron);
        logger.info("Patron added: {}", patron.getId());
    }

    public void removePatron(String patronId) {
        if (!patrons.containsKey(patronId)) {
            throw new PatronNotFoundException("No patron found with ID: " + patronId);
        }
        patrons.remove(patronId);
        logger.info("Patron removed: {}", patronId);
    }

    public void updatePatron(Patron patron) {
        if (patron == null) {
            throw new IllegalArgumentException("Patron must not be null.");
        }
        if (!patrons.containsKey(patron.getId())) {
            throw new PatronNotFoundException("No patron found with ID: " + patron.getId());
        }
        patrons.put(patron.getId(), patron);
        logger.info("Patron updated: {}", patron.getId());
    }

    public Optional<Patron> findPatronById(String patronId) {
        return Optional.ofNullable(patrons.get(patronId));
    }

    /** Lookup that throws when the patron is absent — for callers that require the patron. */
    public Patron getByIdOrThrow(String patronId) {
        Patron patron = patrons.get(patronId);
        if (patron == null) {
            throw new PatronNotFoundException("No patron found with ID: " + patronId);
        }
        return patron;
    }

    public List<Patron> listAllPatrons() {
        return new ArrayList<>(patrons.values());
    }
}
