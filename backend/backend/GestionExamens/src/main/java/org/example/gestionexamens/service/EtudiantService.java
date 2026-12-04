package org.example.gestionexamens.service;

import org.example.gestionexamens.entite.Etudiant;
import org.example.gestionexamens.entite.Role;
import org.example.gestionexamens.repository.EtudiantRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EtudiantService {

    public static final String EN_ATTENTE = "EN_ATTENTE";
    public static final String VALIDE = "VALIDE";

    private final EtudiantRepository etudiantRepository;

    private final EmailService emailService;

    private final org.example.gestionexamens.repository.NoteRepository noteR;
    private final org.example.gestionexamens.repository.ResetTokenRepository tokenR;
    private final org.example.gestionexamens.config.Jetons jetons;
    private final PlanificationService planification;
    private final org.example.gestionexamens.repository.ClasseRepository classeR;

    public EtudiantService(EtudiantRepository etudiantR, EmailService emailService,
                           org.example.gestionexamens.repository.NoteRepository noteR,
                           org.example.gestionexamens.repository.ResetTokenRepository tokenR,
                           org.example.gestionexamens.config.Jetons jetons,
                           PlanificationService planification,
                           org.example.gestionexamens.repository.ClasseRepository classeR) {
        this.classeR = classeR;
        this.noteR = noteR;
        this.tokenR = tokenR;
        this.jetons = jetons;
        this.planification = planification;
        this.etudiantRepository = etudiantR;
        this.emailService = emailService;
    }

    // Ajouter un étudiant (par l'admin => directement validé)
    @org.springframework.transaction.annotation.Transactional
    public Etudiant ajouterEtudiant(Etudiant etudiant) {
        etudiant.setRole(Role.ETUDIANT);
        if (etudiant.getClasse() != null) {
            etudiant.setClasse(classeR.findById(etudiant.getClasse().getId()).orElse(null));
        }
        if (etudiant.getStatutCompte() == null) {
            etudiant.setStatutCompte(VALIDE);
        }
        Etudiant cree = etudiantRepository.save(etudiant);
        planification.synchroniserPlaces(cree);
        return cree;
    }

    // Tous les étudiants
    public List<Etudiant> afficherEtudiants() {
        return etudiantRepository.findAll();
    }

    // Étudiants validés
    public List<Etudiant> afficherValides() {
        return etudiantRepository.findByStatutCompte(VALIDE);
    }

    // Demandes d'inscription en attente
    public List<Etudiant> afficherDemandes() {
        return etudiantRepository.findByStatutCompte(EN_ATTENTE);
    }

    // Chercher par ID
    public Optional<Etudiant> chercherEtudiant(Long id) {
        return etudiantRepository.findById(id);
    }

    // Modifier
    @org.springframework.transaction.annotation.Transactional
    public Etudiant modifierEtudiant(Long id, Etudiant nouveau) {
        Optional<Etudiant> opt = etudiantRepository.findById(id);

        if (opt.isPresent()) {
            Etudiant etudiant = opt.get();

            etudiant.setNom(nouveau.getNom());
            etudiant.setPrenom(nouveau.getPrenom());
            etudiant.setEmail(nouveau.getEmail());
            etudiant.setNumeroInscription(nouveau.getNumeroInscription());

            if (nouveau.getMotDePasse() != null && !nouveau.getMotDePasse().isBlank()) {
                etudiant.setMotDePasse(nouveau.getMotDePasse());
            }
            if (nouveau.getClasse() != null) {
                etudiant.setClasse(classeR.findById(nouveau.getClasse().getId()).orElse(etudiant.getClasse()));
            }
            if (nouveau.getStatutCompte() != null) {
                etudiant.setStatutCompte(nouveau.getStatutCompte());
            }

            Etudiant modifie = etudiantRepository.saveAndFlush(etudiant);
            if (modifie.getClasse() != null) {
                planification.synchroniserPlaces(modifie);
            }
            return modifie;
        }

        return null;
    }

    // Accepter une demande
    @org.springframework.transaction.annotation.Transactional
    public Etudiant accepterDemande(Long id) {
        Optional<Etudiant> opt = etudiantRepository.findById(id);
        if (opt.isPresent()) {
            Etudiant etudiant = opt.get();
            etudiant.setStatutCompte(VALIDE);
            Etudiant sauve = etudiantRepository.save(etudiant);
            planification.synchroniserPlaces(sauve);

            // L'étudiant est prévenu par email (sans bloquer si l'envoi échoue)
            emailService.envoyerCompteValide(sauve.getEmail(), sauve.getPrenom(), sauve.getNom());

            return sauve;
        }
        return null;
    }

    // Refuser une demande (on supprime la demande)
    @org.springframework.transaction.annotation.Transactional
    public void refuserDemande(Long id) {
        Optional<Etudiant> opt = etudiantRepository.findById(id);

        nettoyer(id);
        etudiantRepository.deleteById(id);

        opt.ifPresent(e ->
                emailService.envoyerDemandeRefusee(e.getEmail(), e.getPrenom(), e.getNom())
        );
    }

    // Supprimer
    @org.springframework.transaction.annotation.Transactional
    public void supprimerEtudiant(Long id) {
        nettoyer(id);
        etudiantRepository.deleteById(id);
    }

    private void nettoyer(Long id) {
        noteR.deleteAll(noteR.findByEtudiant_Id(id));
        tokenR.deleteAll(tokenR.findByUtilisateur_Id(id));
        jetons.deconnecterUtilisateur(id);
    }
}
