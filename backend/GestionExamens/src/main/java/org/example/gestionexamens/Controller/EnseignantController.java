
package org.example.gestionexamens.Controller;

import org.example.gestionexamens.entite.Enseignant;
import org.example.gestionexamens.service.EnseignantService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enseignants")
public class EnseignantController {

    private final EnseignantService ensS;

    public EnseignantController(EnseignantService enseignantS) {
        this.ensS = enseignantS;
    }

    @PostMapping
    public Enseignant ajouterEnseignant(@RequestBody Enseignant enseignant) {
        return ensS.ajouterEnseignant(enseignant);
    }

    @GetMapping
    public List<Enseignant> afficherEnseignants() {
        return ensS.afficherEnseignants();
    }

    @GetMapping("/{id}")
    public Enseignant chercherEnseignant(@PathVariable Long id) {
        return ensS.chercherEnseignant(id).orElse(null);
    }

    @PutMapping("/{id}")
    public Enseignant modifierEnseignant(
            @PathVariable Long id,
            @RequestBody Enseignant enseignant) {

        return ensS.modifierEnseignant(id, enseignant);
    }

    @DeleteMapping("/{id}")
    public void supprimerEnseignant(@PathVariable Long id) {
        ensS.supprimerEnseignant(id);
    }
}
