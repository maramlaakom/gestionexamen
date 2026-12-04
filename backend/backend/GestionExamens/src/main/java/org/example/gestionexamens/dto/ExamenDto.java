package org.example.gestionexamens.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record ExamenDto(
        Long id,
        String nom,
        LocalDate dateExamen,
        LocalTime heureDebut,
        LocalTime heureFin,
        Long matiereId,
        String matiereNom,
        String departement,
        String niveau,
        String section,
        List<Ligne> classes) {

    public record Ligne(Long classeId, String classeNom, Long salleId, String salleNom,
                        Long enseignantId, String enseignantNom, long effectif) {}
}
