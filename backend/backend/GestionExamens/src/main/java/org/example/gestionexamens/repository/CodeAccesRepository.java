package org.example.gestionexamens.repository;

import org.example.gestionexamens.entite.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CodeAccesRepository extends JpaRepository<CodeAcces, Long> {
    Optional<CodeAcces> findByCodeIgnoreCase(String code);
}
