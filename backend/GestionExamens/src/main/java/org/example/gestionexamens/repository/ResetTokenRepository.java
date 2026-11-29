package org.example.gestionexamens.repository;

import org.example.gestionexamens.entite.ResetToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ResetTokenRepository extends JpaRepository<ResetToken, Long> {

    Optional<ResetToken> findByTokenHash(String tokenHash);

    List<ResetToken> findByUtilisateur_Id(Long utilisateurId);
}
