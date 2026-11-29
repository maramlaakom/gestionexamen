
package org.example.gestionexamens.service;

import org.example.gestionexamens.entite.Salle;
import org.example.gestionexamens.repository.SalleRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SalleService {

    private final SalleRepository salleRepository;

    public SalleService(SalleRepository salleRepository) {
        this.salleRepository = salleRepository;
    }

    public Salle ajouterSalle(Salle salle) {
        return salleRepository.save(salle);
    }

    public List<Salle> afficherSalles() {
        return salleRepository.findAll();
    }

    public Optional<Salle> chercherSalle(Long id) {
        return salleRepository.findById(id);
    }

    public Salle modifierSalle(Long id, Salle nouvelleSalle) {

        Optional<Salle> salleExistante = salleRepository.findById(id);

        if (salleExistante.isPresent()) {
            Salle salle = salleExistante.get();

            salle.setNom(nouvelleSalle.getNom());
            salle.setCapacite(nouvelleSalle.getCapacite());

            return salleRepository.save(salle);
        }

        return null;
    }

    public void supprimerSalle(Long id) {
        salleRepository.deleteById(id);
    }
}
