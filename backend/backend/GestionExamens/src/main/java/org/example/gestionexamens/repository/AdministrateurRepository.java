package org.example.gestionexamens.repository;

import org.example.gestionexamens.entite.Administrateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdministrateurRepository extends JpaRepository<Administrateur, Long> {
    Optional<Administrateur> findByEmailAndMotDePasse(String email, String motDePasse);
}
