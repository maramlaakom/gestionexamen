package org.example.gestionexamens.Controller;

import org.example.gestionexamens.dto.*;
import org.example.gestionexamens.service.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

/** Données des espaces étudiant et enseignant. L'accès est limité à la personne concernée. */
@RestController
@RequestMapping("/api/espace")
public class EspaceController {

    private final PlanificationService planification;
    private final EnseignantEspaceService espace;

    public EspaceController(PlanificationService planification, EnseignantEspaceService espace) {
        this.planification = planification;
        this.espace = espace;
    }

    @GetMapping("/etudiant/{id}/examens")
    public List<ExamenEtudiantDto> examens(@PathVariable Long id) { return planification.examensDeLEtudiant(id); }

    @GetMapping("/etudiant/{id}/notes")
    public List<Map<String, Object>> notes(@PathVariable Long id) { return espace.notesEtudiant(id); }

    @GetMapping("/enseignant/{id}/surveillances")
    public List<SurveillanceDto> surveillances(@PathVariable Long id) { return planification.surveillancesDeLEnseignant(id); }

    @GetMapping("/enseignant/{id}/classes")
    public List<Map<String, Object>> classes(@PathVariable Long id) { return espace.classes(id); }

    @GetMapping("/enseignant/{id}/notes")
    public List<Map<String, Object>> notesClasse(@PathVariable Long id, @RequestParam Long classeId,
                                                 @RequestParam Long matiereId, @RequestParam String type) {
        return espace.feuilleDeNotes(id, classeId, matiereId, type);
    }

    @PostMapping("/enseignant/{id}/notes")
    public Map<String, String> publier(@PathVariable Long id, @RequestBody NotesPayload p) {
        return espace.publierNotes(id, p);
    }

    @GetMapping("/enseignant/{id}/devoirs")
    public List<Map<String, Object>> devoirs(@PathVariable Long id) { return espace.devoirs(id); }

    @PostMapping(value = "/enseignant/{id}/devoirs", consumes = "multipart/form-data")
    public Map<String, Object> envoyer(@PathVariable Long id, @RequestParam String titre, @RequestParam String type,
                                       @RequestParam Long classeId, @RequestParam Long matiereId,
                                       @RequestParam(required = false) String commentaire,
                                       @RequestParam MultipartFile fichier) {
        return espace.envoyerDevoir(id, titre, type, classeId, matiereId, commentaire, fichier);
    }

    @GetMapping("/enseignant/{id}/demandes")
    public List<Map<String, Object>> demandes(@PathVariable Long id) { return espace.demandes(id); }

    @PostMapping("/enseignant/{id}/demandes")
    public Map<String, Object> demander(@PathVariable Long id, @RequestBody DemandePayload p) {
        return espace.demander(id, p);
    }
}
