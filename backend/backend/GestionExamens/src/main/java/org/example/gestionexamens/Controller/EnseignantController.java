package org.example.gestionexamens.Controller;

import org.example.gestionexamens.entite.Enseignant;
import org.example.gestionexamens.service.EnseignantService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/enseignants")
public class EnseignantController {

    private final EnseignantService service;

    public EnseignantController(EnseignantService service) {
        this.service = service;
    }

    @PostMapping
    public Enseignant ajouter(@RequestBody Enseignant e) { return service.ajouter(e); }

    @GetMapping
    public List<Enseignant> lister() { return service.lister(); }

    @GetMapping("/{id}")
    public Enseignant chercher(@PathVariable Long id) { return service.chercher(id); }

    @PutMapping("/{id}")
    public Enseignant modifier(@PathVariable Long id, @RequestBody Enseignant e) { return service.modifier(id, e); }

    @DeleteMapping("/{id}")
    public void supprimer(@PathVariable Long id) { service.supprimer(id); }
}
