
package org.example.gestionexamens.repository;

import org.example.gestionexamens.entite.Enseignant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {

    Optional<Enseignant> findFirstByEmailIgnoreCaseAndMotDePasse(String email, String motDePasse);
}
