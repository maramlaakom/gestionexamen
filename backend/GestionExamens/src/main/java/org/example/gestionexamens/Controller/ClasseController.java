package org.example.gestionexamens.Controller;

import org.example.gestionexamens.dto.ClasseEffectifDTO;
import org.example.gestionexamens.entite.Classe;
import org.example.gestionexamens.service.ClasseService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/classes")
public class ClasseController {

    private final ClasseService classeService;

    public ClasseController(ClasseService classeService) {
        this.classeService = classeService;
    }

    @PostMapping
    public Classe ajouterClasse(@RequestBody Classe classe) {
        return classeService.ajouterClasse(classe);
    }

    @GetMapping
    public List<Classe> afficherClasses() {
        return classeService.afficherClasses();
    }

    @PutMapping("/{id}")
    public Classe modifierClasse(
            @PathVariable Long id,
            @RequestBody Classe classe) {

        return classeService.modifierClasse(id, classe);
    }

    @DeleteMapping("/{id}")
    public void supprimerClasse(@PathVariable Long id) {
        classeService.supprimerClasse(id);


    }
    @GetMapping("/{id}")
    public  Optional<Classe> chercherClasse(@PathVariable Long id) {
        return classeService.chercherClasse(id);
    }
    @GetMapping("/avec-effectif")
    public List<ClasseEffectifDTO> getClassesAvecEffectif() {
        return classeService.getClassesAvecEffectif();
    }
}
