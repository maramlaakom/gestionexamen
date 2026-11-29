/*
package org.example.gestionexamens.service;

import org.example.gestionexamens.entite.*;
import org.example.gestionexamens.repository.EtudiantRepository;
import org.example.gestionexamens.repository.ExamenRepository;
import org.example.gestionexamens.repository.MatiereRepository;
import org.example.gestionexamens.repository.SalleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

@Service
public class ExamenService {

    private final ExamenRepository examenR;
    private final MatiereRepository matiereR;
    private final SalleRepository salleR;
    private final EtudiantRepository etudiantR;

    public ExamenService(ExamenRepository examenRepository,
                         MatiereRepository matiereRepository,
                         SalleRepository salleRepository,
                         EtudiantRepository etudiantRepository) {

        this.examenR = examenRepository;
        this.matiereR = matiereRepository;
        this.salleR = salleRepository;
        this.etudiantR = etudiantRepository;
    }



    @Transactional(readOnly = true)
    public void verifierConflit(Examen nouveau, Long idIgnore) {

        if (nouveau.getDateExamen() == null ||
                nouveau.getHeureDebut() == null ||
                nouveau.getHeurefin() == null ||
                !nouveau.getHeurefin().isAfter(nouveau.getHeureDebut())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Date ou heures invalides (l'heure de fin doit être après l'heure de début)"
            );
        }

        LocalDateTime debut1 =
                nouveau.getDateExamen().atTime(nouveau.getHeureDebut());

        LocalDateTime fin1 =
                nouveau.getDateExamen().atTime(nouveau.getHeurefin());

        for (Examen ancien : examenR.findByDateExamen(nouveau.getDateExamen())) {

            // Ne pas comparer l'examen avec lui-même lors de la modification
            if (idIgnore != null && ancien.getId().equals(idIgnore)) {
                continue;
            }

            if (ancien.getHeureDebut() == null || ancien.getHeurefin() == null) {
                continue;
            }

            LocalDateTime debut2 =
                    ancien.getDateExamen().atTime(ancien.getHeureDebut());

            LocalDateTime fin2 =
                    ancien.getDateExamen().atTime(ancien.getHeurefin());

            // Vérifier si les deux examens se déroulent au même moment
            boolean conflitHoraire =
                    debut1.isBefore(fin2) && debut2.isBefore(fin1);

            if (!conflitHoraire) {
                continue;
            }

            String autre = " (examen \"" + ancien.getNom() + "\")";

            // Vérifier le conflit des salles
            if (memeElement(nouveau.getSalles(), ancien.getSalles(), Salle::getId)) {
                throw conflit("Cette salle est déjà réservée à cette heure" + autre);
            }

            // Vérifier le conflit des classes
            if (memeElement(nouveau.getClasses(), ancien.getClasses(), Classe::getId)) {
                throw conflit("Cette classe a déjà un examen à cette heure" + autre);
            }

            // Vérifier le conflit des enseignants
            if (memeElement(nouveau.getEnseignants(), ancien.getEnseignants(), Enseignant::getId)) {
                throw conflit("Cet enseignant surveille déjà un examen à cette heure" + autre);
            }
        }

        // Vérifier la capacité totale des salles
        verifierCapacite(nouveau);
    }

    private void verifierCapacite(Examen examen) {

        Set<Salle> salles = examen.getSalles();
        Set<Classe> classes = examen.getClasses();

        if (salles == null || salles.isEmpty() ||
                classes == null || classes.isEmpty()) {
            return;
        }

        long capacite = 0;

        for (Salle s : salles) {

            Salle complete = salleR.findById(s.getId())
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.BAD_REQUEST,
                                    "Salle introuvable (id " + s.getId() + ")"
                            )
                    );

            capacite += complete.getCapacite() == null
                    ? 0
                    : complete.getCapacite();
        }

        long etudiants = 0;

        for (Classe c : classes) {
            etudiants += etudiantR.countByClasse_Id(c.getId());
        }

        if (capacite < etudiants) {
            throw conflit(
                    "Capacité insuffisante : " + capacite +
                            " places pour " + etudiants + " étudiants"
            );
        }
    }

    private ResponseStatusException conflit(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    // Comparer deux ensembles par leurs IDs
    private <T> boolean memeElement(
            Set<T> liste1,
            Set<T> liste2,
            Function<T, Long> obtenirId) {

        if (liste1 == null || liste2 == null) {
            return false;
        }

        for (T element1 : liste1) {
            for (T element2 : liste2) {

                if (Objects.equals(
                        obtenirId.apply(element1),
                        obtenirId.apply(element2))) {
                    return true;
                }
            }
        }

        return false;
    }

    // Ajouter un examen
    @Transactional
    public Examen ajouterExamen(Examen examen) {

        verifierConflit(examen, null);

        // Récupérer les matières envoyées
        Set<Matiere> matieres = examen.getMatieres();

        // Enregistrer d'abord l'examen sans les matières
        examen.setMatieres(null);

        Examen sauvegarde = examenR.save(examen);

        // Associer les matières déjà existantes à l'examen
        if (matieres != null) {

            for (Matiere m : matieres) {

                if (m.getId() == null) {
                    continue;
                }

                matiereR.findById(m.getId()).ifPresent(mat -> {
                    mat.setExamen(sauvegarde);
                    matiereR.save(mat);
                });
            }
        }

        return sauvegarde;
    }

    // Afficher tous les examens
    @Transactional(readOnly = true)
    public List<Examen> afficherExamen() {
        return examenR.findAll();
    }

    // Chercher un examen par son ID
    @Transactional(readOnly = true)
    public Examen chercherExamen(Long id) {
        return examenR.findById(id)
                .orElseThrow(() -> new RuntimeException("Examen introuvable"));
    }

    // Modifier un examen
    @Transactional
    public Examen modifierExamen(Long id, Examen nouvelle) {

        Examen examen = examenR.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Examen introuvable"
                        )
                );

        examen.setNom(nouvelle.getNom());
        examen.setDateExamen(nouvelle.getDateExamen());
        examen.setHeureDebut(nouvelle.getHeureDebut());
        examen.setHeurefin(nouvelle.getHeurefin());

        // Remplacer les relations seulement si elles sont envoyées
        if (nouvelle.getClasses() != null) {
            examen.setClasses(nouvelle.getClasses());
        }

        if (nouvelle.getSalles() != null) {
            examen.setSalles(nouvelle.getSalles());
        }

        if (nouvelle.getEnseignants() != null) {
            examen.setEnseignants(nouvelle.getEnseignants());
        }

        // Vérifier les conflits avant l'enregistrement
        verifierConflit(examen, id);

        return examenR.save(examen);
    }

    // Supprimer un examen
    @Transactional

    public void supprimerExamen(Long id) {

        // Chercher les matières associées à cet examen
        List<Matiere> matieres = matiereR.findByExamen_Id(id);

        // Détacher les matières de l'examen
        for (Matiere m : matieres) {
            m.setExamen(null);
        }

        matiereR.saveAll(matieres);
        matiereR.flush();

        // Supprimer l'examen
        examenR.deleteById(id);
    }

}
*/
