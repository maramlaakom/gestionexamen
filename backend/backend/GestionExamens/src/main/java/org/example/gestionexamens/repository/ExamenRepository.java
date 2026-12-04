
package org.example.gestionexamens.repository;

import org.example.gestionexamens.entite.Examen;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ExamenRepository extends JpaRepository<Examen, Long> {

    List<Examen> findByDateExamen(LocalDate dateExamen);

    List<Examen> findByClasses_Id(Long classeId);

    List<Examen> findByEnseignants_Id(Long enseignantId);

    List<Examen> findByDateExamenGreaterThanEqual(LocalDate date);
}
