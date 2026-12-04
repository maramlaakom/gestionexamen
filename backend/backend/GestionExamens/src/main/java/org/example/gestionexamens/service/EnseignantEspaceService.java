package org.example.gestionexamens.service;

import org.example.gestionexamens.config.Erreurs;
import org.example.gestionexamens.dto.*;
import org.example.gestionexamens.entite.*;
import org.example.gestionexamens.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class EnseignantEspaceService {

    private static final Set<String> TYPES = Set.of("DS", "TP", "EXAMEN");

    private final EnseignantRepository enseignantR;
    private final EtudiantRepository etudiantR;
    private final MatiereRepository matiereR;
    private final NoteRepository noteR;
    private final DevoirRepository devoirR;
    private final DemandeRepository demandeR;

    public EnseignantEspaceService(EnseignantRepository enseignantR, EtudiantRepository etudiantR,
                                   MatiereRepository matiereR, NoteRepository noteR,
                                   DevoirRepository devoirR, DemandeRepository demandeR) {
        this.enseignantR = enseignantR;
        this.etudiantR = etudiantR;
        this.matiereR = matiereR;
        this.noteR = noteR;
        this.devoirR = devoirR;
        this.demandeR = demandeR;
    }

    /** Les classes de l'enseignant, avec leurs étudiants et les matières de leur programme. */
    public List<Map<String, Object>> classes(Long id) {
        return enseignant(id).getClasses().stream()
                .sorted(Comparator.comparing((Classe c) -> String.valueOf(c.getNom())))
                .map(c -> map(
                        "id", c.getId(), "nom", c.getNom(), "departement", c.getDepartement(),
                        "niveau", c.getNiveau(), "section", c.getSection(),
                        "etudiants", etudiantR.findActifsParClasse(c.getId()).stream().map(e -> map(
                                "id", e.getId(), "nom", e.getNom(), "prenom", e.getPrenom(),
                                "email", e.getEmail(), "numeroInscription", e.getNumeroInscription())).toList(),
                        "matieres", matiereR.findAll().stream()
                                .filter(m -> PlanificationService.memeFiliere(c, m))
                                .map(m -> map("id", m.getId(), "nom", m.getNom())).toList()))
                .toList();
    }

    public List<Map<String, Object>> feuilleDeNotes(Long id, Long classeId, Long matiereId, String type) {
        verifierDroit(id, classeId, matiereId, type);
        Map<Long, Double> notes = new HashMap<>();
        noteR.findByMatiere_IdAndTypeAndEtudiant_Classe_Id(matiereId, type, classeId)
                .forEach(n -> notes.put(n.getEtudiant().getId(), n.getValeur()));
        return etudiantR.findActifsParClasse(classeId).stream().map(e -> map(
                "etudiantId", e.getId(), "nom", e.getNom(), "prenom", e.getPrenom(),
                "numeroInscription", e.getNumeroInscription(), "valeur", notes.get(e.getId()))).toList();
    }

    public Map<String, String> publierNotes(Long id, NotesPayload p) {
        Matiere matiere = verifierDroit(id, p.classeId(), p.matiereId(), p.type());
        Enseignant prof = enseignant(id);
        int n = 0;
        for (NotesPayload.Ligne l : p.notes() == null ? List.<NotesPayload.Ligne>of() : p.notes()) {
            if (l.valeur() == null) continue;
            if (l.valeur() < 0 || l.valeur() > 20) throw Erreurs.bad("Chaque note doit être comprise entre 0 et 20");
            Etudiant etu = etudiantR.findById(l.etudiantId()).orElseThrow(() -> Erreurs.bad("Étudiant introuvable"));
            if (etu.getClasse() == null || !etu.getClasse().getId().equals(p.classeId())) {
                throw Erreurs.bad("Cet étudiant n'appartient pas à la classe choisie");
            }
            Note note = noteR.findByEtudiant_IdAndMatiere_IdAndType(etu.getId(), matiere.getId(), p.type())
                    .orElseGet(Note::new);
            note.setEtudiant(etu);
            note.setMatiere(matiere);
            note.setEnseignant(prof);
            note.setType(p.type());
            note.setValeur(l.valeur());
            note.setDatePublication(LocalDateTime.now());
            noteR.save(note);
            n++;
        }
        if (n == 0) throw Erreurs.bad("Saisissez au moins une note");
        return Map.of("message", n + " note(s) publiée(s)");
    }

    public List<Map<String, Object>> notesEtudiant(Long etudiantId) {
        return noteR.findByEtudiant_Id(etudiantId).stream()
                .sorted(Comparator.comparing(Note::getDatePublication).reversed())
                .map(n -> map("id", n.getId(), "matiere", n.getMatiere().getNom(),
                        "coefficient", n.getMatiere().getCofficient(), "type", n.getType(),
                        "valeur", n.getValeur(), "datePublication", n.getDatePublication()))
                .toList();
    }

    public List<Map<String, Object>> devoirs(Long id) {
        return devoirR.findByEnseignant_IdOrderByDateEnvoiDesc(id).stream().map(EnseignantEspaceService::vue).toList();
    }

    public Map<String, Object> envoyerDevoir(Long id, String titre, String type, Long classeId, Long matiereId,
                                             String commentaire, MultipartFile fichier) {
        Matiere matiere = verifierDroit(id, classeId, matiereId, type);
        if (titre == null || titre.isBlank()) throw Erreurs.bad("Le titre est obligatoire");
        byte[] contenu;
        try {
            contenu = fichier.getBytes();
        } catch (IOException e) {
            throw Erreurs.bad("Lecture du fichier impossible");
        }
        if (contenu.length < 5 || !new String(contenu, 0, 5).equals("%PDF-")) {
            throw Erreurs.bad("Seuls les fichiers PDF sont acceptés");
        }
        Devoir d = new Devoir();
        d.setTitre(titre.trim());
        d.setType(type);
        d.setCommentaire(commentaire);
        d.setNomFichier(fichier.getOriginalFilename());
        d.setContenu(contenu);
        d.setStatut("ENVOYE");
        d.setDateEnvoi(LocalDateTime.now());
        d.setEnseignant(enseignant(id));
        d.setMatiere(matiere);
        d.setClasse(d.getEnseignant().getClasses().stream()
                .filter(c -> c.getId().equals(classeId)).findFirst().orElseThrow());
        return vue(devoirR.save(d));
    }

    public List<Map<String, Object>> demandes(Long id) {
        return demandeR.findByEnseignant_IdOrderByDateEnvoiDesc(id).stream().map(EnseignantEspaceService::vue).toList();
    }

    public Map<String, Object> demander(Long id, DemandePayload p) {
        boolean indispo = "INDISPONIBILITE".equals(p.type());
        if (!indispo && !"MESSAGE".equals(p.type())) throw Erreurs.bad("Type de demande inconnu");
        if (indispo && (p.dateConcernee() == null || p.dateConcernee().isBefore(LocalDate.now()))) {
            throw Erreurs.bad("Choisissez une date à venir");
        }
        if (p.message() == null || p.message().isBlank() || p.message().length() > 1000) {
            throw Erreurs.bad("Écrivez un message (1000 caractères maximum)");
        }
        Demande d = new Demande();
        d.setType(p.type());
        d.setDateConcernee(indispo ? p.dateConcernee() : null);
        d.setMessage(p.message().trim());
        d.setStatut("EN_ATTENTE");
        d.setDateEnvoi(LocalDateTime.now());
        d.setEnseignant(enseignant(id));
        return vue(demandeR.save(d));
    }

    // ----------------

    public static Map<String, Object> vue(Devoir d) {
        return map("id", d.getId(), "titre", d.getTitre(), "type", d.getType(), "commentaire", d.getCommentaire(),
                "nomFichier", d.getNomFichier(), "statut", d.getStatut(), "dateEnvoi", d.getDateEnvoi(),
                "matiere", d.getMatiere().getNom(), "classe", d.getClasse().getNom(),
                "enseignant", d.getEnseignant().getPrenom() + " " + d.getEnseignant().getNom());
    }

    public static Map<String, Object> vue(Demande d) {
        return map("id", d.getId(), "type", d.getType(), "dateConcernee", d.getDateConcernee(),
                "message", d.getMessage(), "statut", d.getStatut(), "reponse", d.getReponse(),
                "dateEnvoi", d.getDateEnvoi(),
                "enseignant", d.getEnseignant().getPrenom() + " " + d.getEnseignant().getNom());
    }

    private static Map<String, Object> map(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put((String) kv[i], kv[i + 1]);
        return m;
    }

    private Enseignant enseignant(Long id) {
        return enseignantR.findById(id).orElseThrow(() -> Erreurs.introuvable("Enseignant introuvable"));
    }

    private Matiere verifierDroit(Long id, Long classeId, Long matiereId, String type) {
        if (!TYPES.contains(type)) throw Erreurs.bad("Type inconnu");
        Classe classe = enseignant(id).getClasses().stream().filter(c -> c.getId().equals(classeId)).findFirst()
                .orElseThrow(() -> Erreurs.bad("Cette classe ne vous est pas affectée"));
        Matiere m = matiereR.findById(matiereId).orElseThrow(() -> Erreurs.bad("Matière introuvable"));
        if (!PlanificationService.memeFiliere(classe, m)) throw Erreurs.bad("Cette matière n'est pas enseignée dans cette classe");
        return m;
    }
}
