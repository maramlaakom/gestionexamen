package org.example.gestionexamens.Controller;

import org.example.gestionexamens.entite.Etudiant;
import org.example.gestionexamens.service.EtudiantService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/etudiants")
public class EtudiantController {

    private final EtudiantService etuS;

    public EtudiantController(EtudiantService etudiantS) {
        this.etuS = etudiantS;
    }

    @PostMapping
    public Etudiant ajouterEtudiant(@RequestBody Etudiant etudiant) {
        return etuS.ajouterEtudiant(etudiant);
    }

    @GetMapping
    public List<Etudiant> afficherEtudiants() {
        return etuS.afficherEtudiants();
    }

    @GetMapping("/valides")
    public List<Etudiant> afficherValides() {
        return etuS.afficherValides();
    }

    @GetMapping("/demandes")
    public List<Etudiant> afficherDemandes() {
        return etuS.afficherDemandes();
    }

    @GetMapping("/{id}")
    public Etudiant chercherEtudiant(@PathVariable Long id) {
        return etuS.chercherEtudiant(id).orElse(null);
    }

    @PutMapping("/{id}")
    public Etudiant modifierEtudiant(@PathVariable Long id,
                                     @RequestBody Etudiant etudiant) {
        return etuS.modifierEtudiant(id, etudiant);
    }

    @PutMapping("/{id}/accepter")
    public Etudiant accepterDemande(@PathVariable Long id) {
        return etuS.accepterDemande(id);
    }

    @DeleteMapping("/{id}/refuser")
    public void refuserDemande(@PathVariable Long id) {
        etuS.refuserDemande(id);
    }

    @DeleteMapping("/{id}")
    public void supprimerEtudiant(@PathVariable Long id) {
        etuS.supprimerEtudiant(id);
    }
}