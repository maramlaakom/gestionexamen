package org.example.gestionexamens.repository;

import org.example.gestionexamens.entite.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    // L'email doit être unique pour tous les rôles (admin, enseignant, étudiant)
    boolean existsByEmailIgnoreCase(String email);

    Optional<Utilisateur> findFirstByEmailIgnoreCase(String email);
}
