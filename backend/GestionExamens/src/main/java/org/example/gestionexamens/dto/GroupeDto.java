package org.example.gestionexamens.dto;

public record GroupeDto(
        Long classeId,
        String classeNom,
        String departement,
        Integer numero,
        Integer effectif,
        Long salleId,
        String salleNom,
        Long enseignantId,
        String enseignantNom) {
}
