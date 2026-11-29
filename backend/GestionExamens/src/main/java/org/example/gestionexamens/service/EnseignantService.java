
package org.example.gestionexamens.service;

import org.example.gestionexamens.entite.Enseignant;
import org.example.gestionexamens.repository.EnseignantRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EnseignantService {

    private final EnseignantRepository enseignantRepository;

    public EnseignantService(EnseignantRepository enseignantR) {
        this.enseignantRepository = enseignantR;
    }

    // Ajouter un enseignant
    public Enseignant ajouterEnseignant(Enseignant enseignant) {
        return enseignantRepository.save(enseignant);
    }

    // Afficher tous les enseignants
    public List<Enseignant> afficherEnseignants() {
        return enseignantRepository.findAll();
    }

    // Chercher un enseignant par ID
    public Optional<Enseignant> chercherEnseignant(Long id) {
        return enseignantRepository.findById(id);
    }

    // Modifier un enseignant
    public Enseignant modifierEnseignant(Long id, Enseignant nouvelEnseignant) {

        Optional<Enseignant> enseignantId =
                enseignantRepository.findById(id);

        if (enseignantId.isPresent()) {

            Enseignant enseignant = enseignantId.get();

            enseignant.setNom(nouvelEnseignant.getNom());
            enseignant.setPrenom(nouvelEnseignant.getPrenom());
            enseignant.setEmail(nouvelEnseignant.getEmail());
            enseignant.setMotDePasse(nouvelEnseignant.getMotDePasse());
            enseignant.setCodeEnseignant(nouvelEnseignant.getCodeEnseignant());

            return enseignantRepository.save(enseignant);
        }

        return null;
    }

    // Supprimer un enseignant
    public void supprimerEnseignant(Long id) {
        enseignantRepository.deleteById(id);
    }
}
