package org.example.gestionexamens.Controller;

import org.example.gestionexamens.entite.Matiere;
import org.example.gestionexamens.service.MatiereService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/matieres")
public class MatierController {

    private final MatiereService service;

    public MatierController(MatiereService service) {
        this.service = service;
    }

    @PostMapping
    public Matiere ajouter(@RequestBody Matiere m) { return service.ajouter(m); }

    @GetMapping
    public List<Matiere> lister() { return service.lister(); }

    @GetMapping("/{id}")
    public Matiere chercher(@PathVariable Long id) { return service.chercher(id); }

    @PutMapping("/{id}")
    public Matiere modifier(@PathVariable Long id, @RequestBody Matiere m) { return service.modifier(id, m); }

    @DeleteMapping("/{id}")
    public void supprimer(@PathVariable Long id) { service.supprimer(id); }
}
