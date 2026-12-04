package org.example.gestionexamens.service;

import org.example.gestionexamens.config.Erreurs;
import org.example.gestionexamens.config.Jetons;
import org.example.gestionexamens.entite.*;
import org.example.gestionexamens.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class EnseignantService {

    private final EnseignantRepository enseignantR;
    private final UtilisateurRepository utilisateurR;
    private final ClasseRepository classeR;
    private final ExamenRepository examenR;
    private final NoteRepository noteR;
    private final DevoirRepository devoirR;
    private final DemandeRepository demandeR;
    private final ResetTokenRepository tokenR;
    private final Jetons jetons;

    public EnseignantService(EnseignantRepository enseignantR, UtilisateurRepository utilisateurR,
                             ClasseRepository classeR, ExamenRepository examenR, NoteRepository noteR,
                             DevoirRepository devoirR, DemandeRepository demandeR,
                             ResetTokenRepository tokenR, Jetons jetons) {
        this.enseignantR = enseignantR;
        this.utilisateurR = utilisateurR;
        this.classeR = classeR;
        this.examenR = examenR;
        this.noteR = noteR;
        this.devoirR = devoirR;
        this.demandeR = demandeR;
        this.tokenR = tokenR;
        this.jetons = jetons;
    }

    @Transactional
    public Enseignant ajouter(Enseignant e) {
        e.setId(null);
        e.setRole(Role.ENSEIGNANT);
        controler(e, null);
        if (e.getMotDePasse() == null || e.getMotDePasse().length() < 6) {
            throw Erreurs.bad("Le mot de passe doit contenir au moins 6 caractères");
        }
        e.setClasses(charger(e.getClasses()));
        return enseignantR.save(e);
    }

    public List<Enseignant> lister() {
        return enseignantR.findAll();
    }

    public Enseignant chercher(Long id) {
        return enseignantR.findById(id).orElseThrow(() -> Erreurs.introuvable("Enseignant introuvable"));
    }

    @Transactional
    public Enseignant modifier(Long id, Enseignant n) {
        Enseignant e = chercher(id);
        controler(n, e);
        e.setNom(n.getNom().trim());
        e.setPrenom(n.getPrenom().trim());
        e.setEmail(n.getEmail().trim());
        e.setCodeEnseignant(n.getCodeEnseignant());
        // Champ vide = mot de passe inchangé
        if (n.getMotDePasse() != null && !n.getMotDePasse().isBlank()) {
            if (n.getMotDePasse().length() < 6) throw Erreurs.bad("Le mot de passe doit contenir au moins 6 caractères");
            e.setMotDePasse(n.getMotDePasse());
        }
        if (n.getClasses() != null) {
            e.setClasses(charger(n.getClasses()));
        }
        return enseignantR.save(e);
    }

    /** Détache l'enseignant de tout ce qui le référence avant de le supprimer. */
    @Transactional
    public void supprimer(Long id) {
        Enseignant e = chercher(id);
        for (Examen ex : examenR.findByEnseignants_Id(id)) {
            ex.getEnseignants().removeIf(x -> x.getId().equals(id));
            for (ExamenGroupe g : ex.getGroupes()) {
                if (g.getEnseignant() != null && g.getEnseignant().getId().equals(id)) g.setEnseignant(null);
            }
        }
        noteR.findByEnseignant_Id(id).forEach(n -> n.setEnseignant(null));
        devoirR.deleteAll(devoirR.findByEnseignant_IdOrderByDateEnvoiDesc(id));
        demandeR.deleteAll(demandeR.findByEnseignant_IdOrderByDateEnvoiDesc(id));
        tokenR.deleteAll(tokenR.findByUtilisateur_Id(id));
        e.getClasses().clear();
        enseignantR.delete(e);
        jetons.deconnecterUtilisateur(id);
    }

    private void controler(Enseignant n, Enseignant actuel) {
        if (n.getNom() == null || n.getNom().isBlank() || n.getPrenom() == null || n.getPrenom().isBlank()) {
            throw Erreurs.bad("Le nom et le prénom sont obligatoires");
        }
        if (n.getEmail() == null || !n.getEmail().trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw Erreurs.bad("Adresse email invalide");
        }
        boolean change = actuel == null || !n.getEmail().trim().equalsIgnoreCase(actuel.getEmail());
        if (change && utilisateurR.existsByEmailIgnoreCase(n.getEmail().trim())) {
            throw Erreurs.conflit("Un compte existe déjà avec cet email");
        }
    }

    private Set<Classe> charger(Set<Classe> demandees) {
        if (demandees == null) return new HashSet<>();
        return new HashSet<>(classeR.findAllById(demandees.stream().map(Classe::getId).toList()));
    }
}
