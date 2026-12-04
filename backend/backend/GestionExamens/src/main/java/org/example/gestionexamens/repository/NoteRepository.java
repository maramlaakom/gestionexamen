package org.example.gestionexamens.repository;

import org.example.gestionexamens.entite.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByEtudiant_Id(Long id);
    List<Note> findByEnseignant_Id(Long id);
    List<Note> findByMatiere_IdAndTypeAndEtudiant_Classe_Id(Long matiereId, String type, Long classeId);
    Optional<Note> findByEtudiant_IdAndMatiere_IdAndType(Long etudiantId, Long matiereId, String type);
    boolean existsByMatiere_Id(Long id);
}
