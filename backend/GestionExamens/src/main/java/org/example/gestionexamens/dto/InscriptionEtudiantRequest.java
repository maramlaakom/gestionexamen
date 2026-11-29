package org.example.gestionexamens.dto;

public record InscriptionEtudiantRequest(
        String nom,
        String prenom,
        String email,
        String motDePasse,
        Integer numeroInscription,
        String niveau,
        String departement,
        Long classeId) {
}
