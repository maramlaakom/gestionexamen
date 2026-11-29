package org.example.gestionexamens.service;

import org.example.gestionexamens.entite.Classe;

import org.example.gestionexamens.entite.Matiere;
import org.example.gestionexamens.repository.MatiereRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service
public class MatiereService {
    private final MatiereRepository  matiereRepository;

    public MatiereService(MatiereRepository  matiereR) {
        this.matiereRepository= matiereR;
    }


    public Matiere ajoutermatiere(Matiere matiere) {
        return matiereRepository.save(matiere);
    }


    public List<Matiere> afficherMatiere() {
        return matiereRepository.findAll();
    }


    public Optional<Matiere> chercherClasse(Long id) {
        return matiereRepository.findById(id);
    }


    public Matiere modifierClasse(Long id,Matiere nouvellemat) {
        Optional<Matiere> matid = matiereRepository.findById(id);

        if (matid.isPresent()) {
            Matiere mat = matid.get();
            mat.setNom(nouvellemat.getNom());
            mat.setSemestre(nouvellemat.getSemestre());
            mat.setCofficient(nouvellemat.getCofficient());
            return matiereRepository.save(mat);
        }

        return null;
    }


    public void supprimerMatiere(Long id) {
        matiereRepository.deleteById(id);
    }
}
