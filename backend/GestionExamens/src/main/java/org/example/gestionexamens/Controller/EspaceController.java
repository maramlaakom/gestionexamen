package org.example.gestionexamens.Controller;

import org.example.gestionexamens.dto.ExamenEtudiantDto;
import org.example.gestionexamens.dto.SurveillanceDto;
import org.example.gestionexamens.service.PlanificationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Données des espaces étudiant et enseignant. */
@RestController
@RequestMapping("/api/espace")
public class EspaceController {

    private final PlanificationService planS;

    public EspaceController(PlanificationService planS) {
        this.planS = planS;
    }

    /** Examens d'un étudiant avec SA salle et SA place. */
    @GetMapping("/etudiant/{id}/examens")
    public List<ExamenEtudiantDto> examensEtudiant(@PathVariable Long id) {
        return planS.examensDeLEtudiant(id);
    }

    /** Salles surveillées par un enseignant. */
    @GetMapping("/enseignant/{id}/surveillances")
    public List<SurveillanceDto> surveillancesEnseignant(@PathVariable Long id) {
        return planS.surveillancesDeLEnseignant(id);
    }
}
