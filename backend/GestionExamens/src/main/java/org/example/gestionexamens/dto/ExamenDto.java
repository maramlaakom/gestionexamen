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
        Integer dureeMinutes,
        Long matiereId,
        String matiereNom,
        String semestre,
        List<ClasseRef> classes,
        List<GroupeDto> groupes) {

    public record ClasseRef(Long id, String nom, String niveau, String departement) {
    }
}
