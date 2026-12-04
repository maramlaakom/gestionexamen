package org.example.gestionexamens.Controller;

import org.example.gestionexamens.dto.InscriptionEtudiantRequest;
import org.example.gestionexamens.entite.Administrateur;
import org.example.gestionexamens.entite.Classe;
import org.example.gestionexamens.entite.Etudiant;
import org.example.gestionexamens.entite.Role;
import org.example.gestionexamens.repository.AdministrateurRepository;
import org.example.gestionexamens.repository.ClasseRepository;
import org.example.gestionexamens.entite.Enseignant;
import org.example.gestionexamens.repository.EnseignantRepository;
import org.example.gestionexamens.repository.EtudiantRepository;
import org.example.gestionexamens.repository.UtilisateurRepository;
import org.example.gestionexamens.service.EmailService;
import org.example.gestionexamens.service.EtudiantService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String EMAIL_REGEX = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";
    private static final int MOT_DE_PASSE_MIN = 6;

    private final AdministrateurRepository administrateurRepository;
    private final EtudiantRepository etudiantRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ClasseRepository classeRepository;
    private final EnseignantRepository enseignantRepository;
    private final EmailService emailService;
    private final org.example.gestionexamens.config.Jetons jetons;
    private final org.example.gestionexamens.repository.CodeAccesRepository codeRepository;

    public AuthController(AdministrateurRepository administrateurRepository,
                          EtudiantRepository etudiantRepository,
                          UtilisateurRepository utilisateurRepository,
                          ClasseRepository classeRepository,
                          EnseignantRepository enseignantRepository,
                          EmailService emailService,
                          org.example.gestionexamens.config.Jetons jetons,
                          org.example.gestionexamens.repository.CodeAccesRepository codeRepository) {
        this.jetons = jetons;
        this.codeRepository = codeRepository;
        this.administrateurRepository = administrateurRepository;
        this.etudiantRepository = etudiantRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.classeRepository = classeRepository;
        this.enseignantRepository = enseignantRepository;
        this.emailService = emailService;
    }

    // ------------------------------------------------------------------
    // ADMIN (inchangé)
    // ------------------------------------------------------------------

    @PostMapping("/login/admin")
    public ResponseEntity<?> loginAdmin(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String motDePasse = body.get("motDePasse");

        Optional<Administrateur> admin =
                administrateurRepository.findByEmailAndMotDePasse(email, motDePasse);

        if (admin.isPresent()) {
            return ResponseEntity.ok(Map.of(
                    "token", jetons.creer(admin.get().getId(), "ADMIN"),
                    "id", admin.get().getId(),
                    "email", admin.get().getEmail(),
                    "role", "ADMIN"
            ));
        }
        return ResponseEntity.status(401).body(Map.of("message", "Identifiants incorrects"));
    }

    // ------------------------------------------------------------------
    // ETUDIANT : connexion
    // ------------------------------------------------------------------

    @PostMapping("/login/etudiant")
    public ResponseEntity<?> loginEtudiant(@RequestBody Map<String, String> body) {

        String email = nettoyer(body.get("email"));
        String motDePasse = body.get("motDePasse");

        if (email.isEmpty() || motDePasse == null || motDePasse.isEmpty()) {
            return erreur(400, "Veuillez saisir votre email et votre mot de passe");
        }

        Optional<Etudiant> opt =
                etudiantRepository.findFirstByEmailIgnoreCaseAndMotDePasse(email, motDePasse);

        if (opt.isEmpty()) {
            return erreur(401, "Email ou mot de passe incorrect");
        }

        Etudiant etudiant = opt.get();

        // Identifiants corrects mais compte pas encore accepté par l'admin
        if (EtudiantService.EN_ATTENTE.equals(etudiant.getStatutCompte())) {
            return erreur(403, "Votre inscription est en attente de validation par l'administrateur");
        }

        Classe classe = etudiant.getClasse();

        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("id", etudiant.getId());
        reponse.put("nom", etudiant.getNom());
        reponse.put("prenom", etudiant.getPrenom());
        reponse.put("email", etudiant.getEmail());
        reponse.put("role", "ETUDIANT");
        reponse.put("token", jetons.creer(etudiant.getId(), "ETUDIANT"));
        reponse.put("classeId", classe == null ? null : classe.getId());
        reponse.put("classeNom", classe == null ? null : classe.getNom());

        return ResponseEntity.ok(reponse);
    }

    // ------------------------------------------------------------------
    // ENSEIGNANT : connexion
    // ------------------------------------------------------------------

    @PostMapping("/login/enseignant")
    public ResponseEntity<?> loginEnseignant(@RequestBody Map<String, String> body) {

        String email = nettoyer(body.get("email"));
        String motDePasse = body.get("motDePasse");

        if (email.isEmpty() || motDePasse == null || motDePasse.isEmpty()) {
            return erreur(400, "Veuillez saisir votre email et votre mot de passe");
        }

        Optional<Enseignant> opt =
                enseignantRepository.findFirstByEmailIgnoreCaseAndMotDePasse(email, motDePasse);

        if (opt.isEmpty()) {
            return erreur(401, "Email ou mot de passe incorrect");
        }

        Enseignant e = opt.get();

        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("id", e.getId());
        reponse.put("nom", e.getNom());
        reponse.put("prenom", e.getPrenom());
        reponse.put("email", e.getEmail());
        reponse.put("role", "ENSEIGNANT");
        reponse.put("token", jetons.creer(e.getId(), "ENSEIGNANT"));

        return ResponseEntity.ok(reponse);
    }

    @PostMapping("/deconnexion")
    public void deconnexion(@RequestHeader(value = "Authorization", required = false) String entete) {
        if (entete != null && entete.startsWith("Bearer ")) {
            jetons.supprimer(entete.substring(7));
        }
    }

    // ------------------------------------------------------------------
    // ENSEIGNANT : création du compte avec un code remis par l'administration
    // ------------------------------------------------------------------
    @PostMapping("/inscription/enseignant")
    @org.springframework.transaction.annotation.Transactional
    public ResponseEntity<?> inscriptionEnseignant(@RequestBody Map<String, String> body) {
        String nom = nettoyer(body.get("nom"));
        String prenom = nettoyer(body.get("prenom"));
        String email = nettoyer(body.get("email")).toLowerCase();
        String motDePasse = body.get("motDePasse");
        String code = nettoyer(body.get("code"));

        if (nom.isEmpty() || prenom.isEmpty()) {
            return erreur(400, "Le nom et le prénom sont obligatoires");
        }
        if (!email.matches(EMAIL_REGEX)) {
            return erreur(400, "Adresse email invalide");
        }
        if (motDePasse == null || motDePasse.length() < MOT_DE_PASSE_MIN) {
            return erreur(400, "Le mot de passe doit contenir au moins " + MOT_DE_PASSE_MIN + " caractères");
        }
        var acces = codeRepository.findByCodeIgnoreCase(code);
        if (acces.isEmpty() || acces.get().isUtilise()) {
            return erreur(400, "Code d'accès invalide ou déjà utilisé. Demandez un code à l'administration.");
        }
        if (utilisateurRepository.existsByEmailIgnoreCase(email)) {
            return erreur(409, "Un compte existe déjà avec cet email");
        }

        Enseignant e = new Enseignant();
        e.setRole(Role.ENSEIGNANT);
        e.setNom(nom);
        e.setPrenom(prenom);
        e.setEmail(email);
        e.setMotDePasse(motDePasse);
        e.setCodeEnseignant(acces.get().getCode());
        enseignantRepository.save(e);

        acces.get().setUtilise(true);
        acces.get().setUtilisePar(prenom + " " + nom);
        codeRepository.save(acces.get());

        return ResponseEntity.status(201).body(Map.of("message", "Compte créé. Vous pouvez maintenant vous connecter."));
    }

    // ------------------------------------------------------------------
    // ETUDIANT : inscription (le compte reste EN_ATTENTE jusqu'à l'admin)
    // ------------------------------------------------------------------

    @PostMapping("/inscription/etudiant")
    public ResponseEntity<?> inscriptionEtudiant(@RequestBody InscriptionEtudiantRequest req) {

        String nom = nettoyer(req.nom());
        String prenom = nettoyer(req.prenom());
        String email = nettoyer(req.email()).toLowerCase();
        String motDePasse = req.motDePasse();

        if (nom.isEmpty() || prenom.isEmpty()) {
            return erreur(400, "Le nom et le prénom sont obligatoires");
        }

        if (!email.matches(EMAIL_REGEX)) {
            return erreur(400, "Adresse email invalide");
        }

        if (motDePasse == null || motDePasse.length() < MOT_DE_PASSE_MIN) {
            return erreur(400, "Le mot de passe doit contenir au moins "
                    + MOT_DE_PASSE_MIN + " caractères");
        }

        if (req.numeroInscription() == null || req.numeroInscription() <= 0) {
            return erreur(400, "Le numéro d'inscription est obligatoire");
        }

        if (req.classeId() == null) {
            return erreur(400, "Veuillez choisir votre classe");
        }

        Optional<Classe> classe = classeRepository.findById(req.classeId());
        if (classe.isEmpty()) {
            return erreur(400, "Classe introuvable");
        }

        // Le niveau et le département choisis doivent correspondre à la classe
        if (!nettoyer(req.niveau()).equalsIgnoreCase(nettoyer(classe.get().getNiveau()))
                || !nettoyer(req.departement()).equalsIgnoreCase(nettoyer(classe.get().getDepartement()))) {
            return erreur(400, "La classe choisie ne correspond pas au niveau ou au département sélectionné");
        }

        if (utilisateurRepository.existsByEmailIgnoreCase(email)) {
            return erreur(409, "Un compte existe déjà avec cet email");
        }

        if (etudiantRepository.existsByNumeroInscription(req.numeroInscription())) {
            return erreur(409, "Ce numéro d'inscription est déjà utilisé");
        }

        Etudiant etudiant = new Etudiant();
        etudiant.setRole(Role.ETUDIANT);
        etudiant.setNom(nom);
        etudiant.setPrenom(prenom);
        etudiant.setEmail(email);
        etudiant.setMotDePasse(motDePasse);
        etudiant.setNumeroInscription(req.numeroInscription());
        etudiant.setClasse(classe.get());
        etudiant.setStatutCompte(EtudiantService.EN_ATTENTE);

        etudiantRepository.save(etudiant);

        // Accusé de réception (sans bloquer l'inscription si l'envoi échoue)
        emailService.envoyerDemandeRecue(email, prenom, nom);

        return ResponseEntity.status(201).body(Map.of(
                "message", "Demande envoyée. Vous pourrez vous connecter dès que l'administrateur aura validé votre compte."
        ));
    }

    // ------------------------------------------------------------------

    private String nettoyer(String s) {
        return s == null ? "" : s.trim();
    }

    private ResponseEntity<Map<String, String>> erreur(int status, String message) {
        return ResponseEntity.status(status).body(Map.of("message", message));
    }
}
