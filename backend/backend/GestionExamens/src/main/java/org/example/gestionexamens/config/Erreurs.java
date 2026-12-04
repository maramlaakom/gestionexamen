package org.example.gestionexamens.config;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class Erreurs {
    public static ResponseStatusException bad(String m) { return new ResponseStatusException(HttpStatus.BAD_REQUEST, m); }
    public static ResponseStatusException conflit(String m) { return new ResponseStatusException(HttpStatus.CONFLICT, m); }
    public static ResponseStatusException introuvable(String m) { return new ResponseStatusException(HttpStatus.NOT_FOUND, m); }
    private Erreurs() {}
}
