package org.example.gestionexamens.repository;

import org.example.gestionexamens.entite.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    long countByClasse_Id(Long classeId);

    /** Étudiants réellement inscrits (les demandes EN_ATTENTE ne comptent pas). */
    @Query("select count(e) from Etudiant e where e.classe.id = :classeId "
            + "and (e.statutCompte is null or e.statutCompte <> 'EN_ATTENTE')")
    long countActifsParClasse(@Param("classeId") Long classeId);

    /** Étudiants actifs d'une classe, dans un ordre stable (numéro d'inscription) : sert à numéroter les places. */
    @Query("select e from Etudiant e where e.classe.id = :classeId "
            + "and (e.statutCompte is null or e.statutCompte <> 'EN_ATTENTE') "
            + "order by e.numeroInscription, e.id")
    List<Etudiant> findActifsParClasse(@Param("classeId") Long classeId);

    List<Etudiant> findByStatutCompte(String valide);

    // Connexion
    Optional<Etudiant> findFirstByEmailIgnoreCaseAndMotDePasse(String email, String motDePasse);

    // Inscription : numéro d'inscription déjà utilisé ?
    boolean existsByNumeroInscription(Integer numeroInscription);
}
