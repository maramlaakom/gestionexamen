package org.example.gestionexamens.repository;

import org.example.gestionexamens.entite.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DemandeRepository extends JpaRepository<Demande, Long> {
    List<Demande> findByEnseignant_IdOrderByDateEnvoiDesc(Long id);
    List<Demande> findAllByOrderByDateEnvoiDesc();
    List<Demande> findByDateConcerneeAndTypeAndStatut(LocalDate date, String type, String statut);
}
