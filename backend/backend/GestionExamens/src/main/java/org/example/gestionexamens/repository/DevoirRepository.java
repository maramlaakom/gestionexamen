package org.example.gestionexamens.repository;

import org.example.gestionexamens.entite.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DevoirRepository extends JpaRepository<Devoir, Long> {
    List<Devoir> findByEnseignant_IdOrderByDateEnvoiDesc(Long id);
    List<Devoir> findAllByOrderByDateEnvoiDesc();
    boolean existsByMatiere_Id(Long id);
}
