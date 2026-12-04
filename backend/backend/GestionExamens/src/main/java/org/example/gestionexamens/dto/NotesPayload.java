package org.example.gestionexamens.dto;

import java.util.List;

public record NotesPayload(Long classeId, Long matiereId, String type, List<Ligne> notes) {
    public record Ligne(Long etudiantId, Double valeur) {}
}
