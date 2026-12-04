package org.example.gestionexamens.service;

import org.example.gestionexamens.config.Erreurs;
import org.example.gestionexamens.config.Referentiel;
import org.example.gestionexamens.entite.Matiere;
import org.example.gestionexamens.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class MatiereService {

    private final MatiereRepository matiereR;
    private final NoteRepository noteR;
    private final DevoirRepository devoirR;

    public MatiereService(MatiereRepository matiereR, NoteRepository noteR, DevoirRepository devoirR) {
        this.matiereR = matiereR;
        this.noteR = noteR;
        this.devoirR = devoirR;
    }

    public Matiere ajouter(Matiere m) {
        m.setId(null);
        controler(m);
        return matiereR.save(m);
    }

    public List<Matiere> lister() {
        return matiereR.findAll();
    }

    public Matiere chercher(Long id) {
        return matiereR.findById(id).orElseThrow(() -> Erreurs.introuvable("Matière introuvable"));
    }

    @Transactional
    public Matiere modifier(Long id, Matiere n) {
        controler(n);
        Matiere m = chercher(id);
        m.setNom(n.getNom());
        m.setSemestre(n.getSemestre());
        m.setCofficient(n.getCofficient());
        m.setDepartement(n.getDepartement());
        m.setNiveau(n.getNiveau());
        m.setSection(n.getSection());
        return matiereR.save(m);
    }

    @Transactional
    public void supprimer(Long id) {
        Matiere m = chercher(id);
        if (m.getExamen() != null || noteR.existsByMatiere_Id(id) || devoirR.existsByMatiere_Id(id)) {
            throw Erreurs.conflit("Impossible de supprimer : cette matière a un examen, des notes ou des devoirs");
        }
        matiereR.delete(m);
    }

    private void controler(Matiere m) {
        if (m.getNom() == null || m.getNom().isBlank()) throw Erreurs.bad("Le nom de la matière est obligatoire");
        m.setSection(Referentiel.verifier(m.getDepartement(), m.getNiveau(), m.getSection()));
    }
}
