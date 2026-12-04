package org.example.gestionexamens.Controller;

import org.example.gestionexamens.config.Erreurs;
import org.example.gestionexamens.config.Referentiel;
import org.example.gestionexamens.entite.*;
import org.example.gestionexamens.repository.*;
import org.example.gestionexamens.service.EnseignantEspaceService;
import org.example.gestionexamens.service.PlanificationService;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.*;

/** Fonctions réservées à l'administration : codes enseignants, devoirs à imprimer, messages. */
@RestController
@RequestMapping("/api")
@Transactional
public class AdminController {

    private final CodeAccesRepository codeR;
    private final DevoirRepository devoirR;
    private final DemandeRepository demandeR;
    private final PlanificationService planification;
    private final SecureRandom random = new SecureRandom();

    public AdminController(CodeAccesRepository codeR, DevoirRepository devoirR, DemandeRepository demandeR,
                           PlanificationService planification) {
        this.codeR = codeR;
        this.devoirR = devoirR;
        this.demandeR = demandeR;
        this.planification = planification;
    }

    @GetMapping("/referentiel")
    public List<Referentiel.Departement> referentiel() { return Referentiel.arbre(); }

    // ---- codes d'accès enseignants ----
    @GetMapping("/codes")
    public List<CodeAcces> codes() { return codeR.findAll(); }

    @PostMapping("/codes")
    public CodeAcces generer() {
        String alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder("ENS-");
        for (int i = 0; i < 8; i++) sb.append(alphabet.charAt(random.nextInt(alphabet.length())));
        CodeAcces c = new CodeAcces();
        c.setCode(sb.toString());
        return codeR.save(c);
    }

    @DeleteMapping("/codes/{id}")
    public void supprimerCode(@PathVariable Long id) { codeR.deleteById(id); }

    // ---- devoirs ----
    @GetMapping("/devoirs")
    public List<Map<String, Object>> devoirs() {
        return devoirR.findAllByOrderByDateEnvoiDesc().stream().map(EnseignantEspaceService::vue).toList();
    }

    @GetMapping("/devoirs/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable Long id) {
        Devoir d = devoir(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(d.getNomFichier() == null ? "devoir.pdf" : d.getNomFichier(), StandardCharsets.UTF_8)
                        .build().toString())
                .body(d.getContenu());
    }

    @PutMapping("/devoirs/{id}/imprime")
    public void imprime(@PathVariable Long id) { devoir(id).setStatut("IMPRIME"); }

    @DeleteMapping("/devoirs/{id}")
    public void supprimerDevoir(@PathVariable Long id) { devoirR.delete(devoir(id)); }

    // ---- messages des enseignants ----
    @GetMapping("/demandes-enseignants")
    public List<Map<String, Object>> demandes() {
        return demandeR.findAllByOrderByDateEnvoiDesc().stream().map(EnseignantEspaceService::vue).toList();
    }

    @PutMapping("/demandes-enseignants/{id}")
    public Map<String, Object> repondre(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Demande d = demandeR.findById(id).orElseThrow(() -> Erreurs.introuvable("Demande introuvable"));
        String statut = body.get("statut");
        if (!"ACCEPTEE".equals(statut) && !"REFUSEE".equals(statut)) throw Erreurs.bad("Statut invalide");
        if (!"EN_ATTENTE".equals(d.getStatut())) throw Erreurs.conflit("Cette demande est déjà traitée");
        d.setStatut(statut);
        d.setReponse(body.get("reponse"));
        demandeR.flush();
        if ("ACCEPTEE".equals(statut) && "INDISPONIBILITE".equals(d.getType())) {
            planification.remplacerSurveillant(d.getEnseignant().getId(), d.getDateConcernee());
        }
        return EnseignantEspaceService.vue(d);
    }

    private Devoir devoir(Long id) {
        return devoirR.findById(id).orElseThrow(() -> Erreurs.introuvable("Devoir introuvable"));
    }
}
