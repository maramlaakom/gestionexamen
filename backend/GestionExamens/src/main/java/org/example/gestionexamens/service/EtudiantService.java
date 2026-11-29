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

    public EtudiantService(EtudiantRepository etudiantR, EmailService emailService) {
        this.etudiantRepository = etudiantR;
        this.emailService = emailService;
    }

    // Ajouter un étudiant (par l'admin => directement validé)
    public Etudiant ajouterEtudiant(Etudiant etudiant) {
        etudiant.setRole(Role.ETUDIANT);
        if (etudiant.getStatutCompte() == null) {
            etudiant.setStatutCompte(VALIDE);
        }
        return etudiantRepository.save(etudiant);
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
                etudiant.setClasse(nouveau.getClasse());
            }
            if (nouveau.getStatutCompte() != null) {
                etudiant.setStatutCompte(nouveau.getStatutCompte());
            }

            return etudiantRepository.save(etudiant);
        }

        return null;
    }

    // Accepter une demande
    public Etudiant accepterDemande(Long id) {
        Optional<Etudiant> opt = etudiantRepository.findById(id);
        if (opt.isPresent()) {
            Etudiant etudiant = opt.get();
            etudiant.setStatutCompte(VALIDE);
            Etudiant sauve = etudiantRepository.save(etudiant);

            // L'étudiant est prévenu par email (sans bloquer si l'envoi échoue)
            emailService.envoyerCompteValide(sauve.getEmail(), sauve.getPrenom(), sauve.getNom());

            return sauve;
        }
        return null;
    }

    // Refuser une demande (on supprime la demande)
    public void refuserDemande(Long id) {
        Optional<Etudiant> opt = etudiantRepository.findById(id);

        etudiantRepository.deleteById(id);

        opt.ifPresent(e ->
                emailService.envoyerDemandeRefusee(e.getEmail(), e.getPrenom(), e.getNom())
        );
    }

    // Supprimer
    public void supprimerEtudiant(Long id) {
        etudiantRepository.deleteById(id);
    }
}