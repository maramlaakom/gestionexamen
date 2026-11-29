package org.example.gestionexamens.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/** Ce que voit un étudiant : SA salle et SA place (pas celles de toute la classe). */
public record ExamenEtudiantDto(
        Long examenId,
        String matiere,
        LocalDate dateExamen,
        LocalTime heureDebut,
        LocalTime heureFin,
        String salle,
        Integer place) {
}
