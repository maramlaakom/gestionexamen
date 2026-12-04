package org.example.gestionexamens.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Un examen : une matière, un créneau, et pour chaque classe sa salle (surveillant facultatif). */
public record ExamenPayload(
        Long matiereId,
        LocalDate dateExamen,
        LocalTime heureDebut,
        LocalTime heureFin,
        List<ClasseSalle> classes) {

    public record ClasseSalle(Long classeId, Long salleId, Long enseignantId) {}
}
