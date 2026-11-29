package org.example.gestionexamens.service;

import org.example.gestionexamens.entite.*;
import org.example.gestionexamens.repository.ResetTokenRepository;
import org.example.gestionexamens.repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;

/** Mot de passe oublié : envoi d'un lien par email, puis choix du nouveau mot de passe. */
@Service
public class RecuperationService {

    public static final int VALIDITE_MINUTES = 30;
    public static final int MOT_DE_PASSE_MIN = 6;

    private static final String EMAIL_REGEX = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";

    private final UtilisateurRepository utilisateurR;
    private final ResetTokenRepository tokenR;
    private final EmailService emailService;
    private final SecureRandom random = new SecureRandom();

    public RecuperationService(UtilisateurRepository utilisateurR,
                               ResetTokenRepository tokenR,
                               EmailService emailService) {
        this.utilisateurR = utilisateurR;
        this.tokenR = tokenR;
        this.emailService = emailService;
    }

    /**
     * Ne révèle JAMAIS si l'email existe : la réponse est la même dans tous les cas.
     * Le lien n'est envoyé que si l'email correspond bien à un compte du bon espace.
     */
    @Transactional
    public void demander(String email, String role) {

        String mail = email == null ? "" : email.trim();

        if (!mail.matches(EMAIL_REGEX)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Adresse email invalide");
        }

        Optional<Utilisateur> opt = utilisateurR.findFirstByEmailIgnoreCase(mail);

        if (opt.isEmpty() || !correspondAuRole(opt.get(), role)) {
            return;
        }

        Utilisateur u = opt.get();

        // Un seul lien valable à la fois
        tokenR.deleteAll(tokenR.findByUtilisateur_Id(u.getId()));

        byte[] octets = new byte[32];
        random.nextBytes(octets);
        String jeton = Base64.getUrlEncoder().withoutPadding().encodeToString(octets);

        ResetToken t = new ResetToken();
        t.setTokenHash(hash(jeton));
        t.setUtilisateur(u);
        t.setExpiration(LocalDateTime.now().plusMinutes(VALIDITE_MINUTES));
        t.setUtilise(false);
        tokenR.save(t);

        String lien = emailService.getFrontendUrl()
                + "/reinitialiser-mot-de-passe?token=" + jeton
                + "&role=" + nomRole(u).toLowerCase();

        emailService.envoyerReinitialisation(
                u.getEmail(), u.getPrenom(), u.getNom(), lien, VALIDITE_MINUTES
        );
    }

    @Transactional
    public String reinitialiser(String jeton, String motDePasse) {

        if (motDePasse == null || motDePasse.length() < MOT_DE_PASSE_MIN) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le mot de passe doit contenir au moins " + MOT_DE_PASSE_MIN + " caractères");
        }

        ResetToken t = jeton == null ? null : tokenR.findByTokenHash(hash(jeton)).orElse(null);

        if (t == null || t.isUtilise() || t.getExpiration().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Ce lien est invalide ou a expiré. Refaites une demande de réinitialisation.");
        }

        Utilisateur u = t.getUtilisateur();

        u.setMotDePasse(motDePasse);
        utilisateurR.save(u);

        t.setUtilise(true);
        tokenR.save(t);

        // Tout autre lien en attente devient inutilisable
        for (ResetToken autre : tokenR.findByUtilisateur_Id(u.getId())) {
            if (!autre.getId().equals(t.getId())) {
                tokenR.delete(autre);
            }
        }

        return nomRole(u);
    }

    // ------------------------------------------------------------------

    private boolean correspondAuRole(Utilisateur u, String role) {

        if (u instanceof Etudiant e && EtudiantService.EN_ATTENTE.equals(e.getStatutCompte())) {
            return false;
        }

        if (role == null || role.isBlank()) {
            return true;
        }

        return nomRole(u).equalsIgnoreCase(role.trim());
    }

    private String nomRole(Utilisateur u) {

        if (u instanceof Administrateur) {
            return "ADMIN";
        }
        if (u instanceof Enseignant) {
            return "ENSEIGNANT";
        }
        if (u instanceof Etudiant) {
            return "ETUDIANT";
        }
        return u.getRole() == null ? "" : u.getRole().name();
    }

    private String hash(String jeton) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256")
                    .digest(jeton.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
