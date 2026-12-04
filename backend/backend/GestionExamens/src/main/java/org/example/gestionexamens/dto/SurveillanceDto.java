package org.example.gestionexamens.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/** Une surveillance d'un enseignant : une salle, une classe, un horaire. */
public record SurveillanceDto(
        Long examenId,
        String matiere,
        LocalDate dateExamen,
        LocalTime heureDebut,
        LocalTime heureFin,
        String salle,
        String classe,
        Integer effectif) {
}
