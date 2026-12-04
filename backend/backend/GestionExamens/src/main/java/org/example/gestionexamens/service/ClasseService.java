
package org.example.gestionexamens.service;
import org.example.gestionexamens.dto.ClasseEffectifDTO;

import org.example.gestionexamens.entite.Classe;
import org.example.gestionexamens.repository.ClasseRepository;
import org.example.gestionexamens.repository.EtudiantRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ClasseService {

    private final ClasseRepository classeRepository;
    private final EtudiantRepository etudiantRepository;

    // Constructor
    public ClasseService(
            ClasseRepository classeRepository,
            EtudiantRepository etudiantRepository
    ) {
        this.classeRepository = classeRepository;
        this.etudiantRepository = etudiantRepository;
    }

    // Ajouter une classe
    public Classe ajouterClasse(Classe classe) {
        classe.setSection(org.example.gestionexamens.config.Referentiel.verifier(
                classe.getDepartement(), classe.getNiveau(), classe.getSection()));
        if (classe.getNom() == null || classe.getNom().isBlank()) {
            throw org.example.gestionexamens.config.Erreurs.bad("Le nom de la classe est obligatoire");
        }
        return classeRepository.save(classe);
    }

    // Afficher toutes les classes
    public List<Classe> afficherClasses() {
        return classeRepository.findAll();
    }

    // Afficher les classes avec le nombre réel d'étudiants
    public List<ClasseEffectifDTO> afficherClassesAvecEffectif() {

        List<Classe> classes = classeRepository.findAll();

        return classes.stream()
                .map(classe -> new ClasseEffectifDTO(
                        classe,
                        etudiantRepository.countActifsParClasse(classe.getId())
                ))
                .toList();
    }

    // Chercher une classe
    public Optional<Classe> chercherClasse(Long id) {
        return classeRepository.findById(id);
    }

    // Modifier une classe
    public Classe modifierClasse(Long id, Classe nouvelleClasse) {

        Optional<Classe> classeExistante = classeRepository.findById(id);

        if (classeExistante.isPresent()) {

            Classe classe = classeExistante.get();

            classe.setNom(nouvelleClasse.getNom());
            classe.setNiveau(nouvelleClasse.getNiveau());
            classe.setDepartement(nouvelleClasse.getDepartement());
            classe.setSection(nouvelleClasse.getSection());

            return classeRepository.save(classe);
        }

        return null;
    }

    // Supprimer une classe
    public void supprimerClasse(Long id) {
        classeRepository.deleteById(id);
    }

    public List<ClasseEffectifDTO> getClassesAvecEffectif() {

        List<Classe> classes = classeRepository.findAll();

        return classes.stream()
                .map(classe -> new ClasseEffectifDTO(
                        classe,
                        etudiantRepository.countActifsParClasse(classe.getId())
                ))
                .toList();
    }
}
