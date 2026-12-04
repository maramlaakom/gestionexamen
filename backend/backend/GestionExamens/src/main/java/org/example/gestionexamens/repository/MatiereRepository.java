
package org.example.gestionexamens.repository;

import org.example.gestionexamens.entite.Matiere;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MatiereRepository extends JpaRepository<Matiere, Long> {

    List<Matiere> findByExamen_Id(Long id);
}
