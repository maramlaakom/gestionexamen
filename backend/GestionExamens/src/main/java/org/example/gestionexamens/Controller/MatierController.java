package org.example.gestionexamens.Controller;

import org.example.gestionexamens.entite.Matiere;

import org.example.gestionexamens.repository.MatiereRepository;
import org.example.gestionexamens.service.MatiereService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/matieres")
public class MatierController {


    private final MatiereService matS;

    public MatierController(MatiereService matiereS) {
        this.matS= matiereS;
    }

    @PostMapping
    public Matiere ajouterMatiere(@RequestBody Matiere mat) {
        return  matS.ajoutermatiere(mat);
    }

    @GetMapping
    public List<Matiere> afficherClasses() {
        return matS.afficherMatiere();
    }
    @PutMapping("/{id}")
    public Matiere modifierMatiere(
            @PathVariable Long id,
            @RequestBody Matiere matiere) {

        return matS.modifierClasse(id, matiere);
    }

    @DeleteMapping("/{id}")
    public void supprimerMatiere(@PathVariable Long id) {
        matS.supprimerMatiere(id);
    }
}
