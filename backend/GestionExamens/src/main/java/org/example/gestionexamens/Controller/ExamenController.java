package org.example.gestionexamens.Controller;

import org.example.gestionexamens.dto.ExamenDto;
import org.example.gestionexamens.dto.ExamenRequest;
import org.example.gestionexamens.service.PlanificationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/examens")
public class ExamenController {

    private final PlanificationService planS;

    public ExamenController(PlanificationService planificationService) {
        this.planS = planificationService;
    }

    @GetMapping
    public List<ExamenDto> afficherExamens() {
        return planS.lister();
    }

    @GetMapping("/{id}")
    public ExamenDto chercherExamen(@PathVariable Long id) {
        return planS.trouver(id);
    }

    // Proposition automatique (rien n'est enregistré)
    @PostMapping("/proposer")
    public ExamenRequest proposer(@RequestBody ExamenRequest req) {
        return planS.proposer(req, null);
    }

    // Proposition pour la modification d'un examen existant
    @PostMapping("/{id}/proposer")
    public ExamenRequest proposerModification(
            @PathVariable Long id,
            @RequestBody ExamenRequest req) {
        return planS.proposer(req, id);
    }

    @PostMapping
    public ExamenDto ajouterExamen(@RequestBody ExamenRequest req) {
        return planS.ajouter(req);
    }

    @PutMapping("/{id}")
    public ExamenDto modifierExamen(
            @PathVariable Long id,
            @RequestBody ExamenRequest req) {
        return planS.modifier(id, req);
    }

    @DeleteMapping("/{id}")
    public void supprimerExamen(@PathVariable Long id) {
        planS.supprimer(id);
    }
}
