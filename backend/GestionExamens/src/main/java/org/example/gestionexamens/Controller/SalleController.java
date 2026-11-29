
package org.example.gestionexamens.Controller;

import org.example.gestionexamens.entite.Salle;
import org.example.gestionexamens.service.SalleService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/salles")
public class SalleController {

    private final SalleService salleService;

    public SalleController(SalleService salleService) {
        this.salleService = salleService;
    }

    @PostMapping
    public Salle ajouterSalle(@RequestBody Salle salle) {
        return salleService.ajouterSalle(salle);
    }

    @GetMapping
    public List<Salle> afficherSalles() {
        return salleService.afficherSalles();
    }

    @PutMapping("/{id}")
    public Salle modifierSalle(
            @PathVariable Long id,
            @RequestBody Salle salle) {

        return salleService.modifierSalle(id, salle);
    }

    @DeleteMapping("/{id}")
    public void supprimerSalle(@PathVariable Long id) {
        salleService.supprimerSalle(id);
    }

    @GetMapping("/{id}")
    public Optional<Salle> chercherSalle(@PathVariable Long id) {
        return salleService.chercherSalle(id);
    }
}
