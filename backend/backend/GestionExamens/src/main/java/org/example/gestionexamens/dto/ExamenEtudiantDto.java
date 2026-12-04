package org.example.gestionexamens.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/** Ce que voit un étudiant : SA classe, SA salle et SA place. */
public record ExamenEtudiantDto(
        Long examenId,
        String matiere,
        LocalDate dateExamen,
        LocalTime heureDebut,
        LocalTime heureFin,
        String classe,
        String salle,
        Integer place) {}
