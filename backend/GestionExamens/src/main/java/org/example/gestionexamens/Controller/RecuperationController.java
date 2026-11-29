package org.example.gestionexamens.Controller;

import org.example.gestionexamens.dto.MotDePasseOublieRequest;
import org.example.gestionexamens.dto.ReinitialisationRequest;
import org.example.gestionexamens.service.RecuperationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class RecuperationController {

    private final RecuperationService service;

    public RecuperationController(RecuperationService service) {
        this.service = service;
    }

    /** Même réponse que l'email existe ou non (pas de fuite d'information). */
    @PostMapping("/mot-de-passe-oublie")
    public ResponseEntity<?> motDePasseOublie(@RequestBody MotDePasseOublieRequest req) {
        service.demander(req.email(), req.role());
        return ResponseEntity.ok(Map.of(
                "message",
                "Si un compte correspond à cet email, un lien de réinitialisation vient d'être envoyé."
        ));
    }

    @PostMapping("/reinitialiser-mot-de-passe")
    public ResponseEntity<?> reinitialiser(@RequestBody ReinitialisationRequest req) {
        String role = service.reinitialiser(req.token(), req.motDePasse());
        return ResponseEntity.ok(Map.of(
                "message", "Votre mot de passe a été modifié. Vous pouvez vous connecter.",
                "role", role
        ));
    }
}
