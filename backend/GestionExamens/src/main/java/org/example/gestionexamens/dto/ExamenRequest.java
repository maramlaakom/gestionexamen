package org.example.gestionexamens.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Ce que l'admin envoie. Seuls matiereId, dateExamen et classeIds sont obligatoires :
 * si heureDebut / groupes sont absents, l'application les propose elle-même.
 */
public record ExamenRequest(
        String nom,
        Long matiereId,
        LocalDate dateExamen,
        LocalTime heureDebut,
        @JsonAlias({"heurefin", "heureFin"}) LocalTime heureFin,
        Integer dureeMinutes,
        List<Long> classeIds,
        List<GroupeDto> groupes) {
}
