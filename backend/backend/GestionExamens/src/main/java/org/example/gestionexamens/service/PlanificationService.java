package org.example.gestionexamens.service;

import org.example.gestionexamens.config.Erreurs;
import org.example.gestionexamens.config.Referentiel;
import org.example.gestionexamens.dto.*;
import org.example.gestionexamens.entite.*;
import org.example.gestionexamens.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

/**
 * Planification des examens : l'admin choisit, pour chaque matière, un créneau puis une salle par classe.
 * Une salle, une classe ou un surveillant ne peuvent jamais être pris deux fois en même temps.
 * Chaque étudiant reçoit automatiquement un numéro de place.
 */
@Service
public class PlanificationService {

    public static final LocalTime OUVERTURE = LocalTime.of(8, 30);
    public static final LocalTime FERMETURE = LocalTime.of(18, 0);

    private final ExamenRepository examenR;
    private final MatiereRepository matiereR;
    private final ClasseRepository classeR;
    private final SalleRepository salleR;
    private final EnseignantRepository enseignantR;
    private final EtudiantRepository etudiantR;
    private final DemandeRepository demandeR;
    private final EmailService emailService;

    public PlanificationService(ExamenRepository examenR, MatiereRepository matiereR, ClasseRepository classeR,
                                SalleRepository salleR, EnseignantRepository enseignantR,
                                EtudiantRepository etudiantR, DemandeRepository demandeR,
                                EmailService emailService) {
        this.examenR = examenR;
        this.matiereR = matiereR;
        this.classeR = classeR;
        this.salleR = salleR;
        this.enseignantR = enseignantR;
        this.etudiantR = etudiantR;
        this.demandeR = demandeR;
        this.emailService = emailService;
    }

    // ---------------- lecture ----------------

    @Transactional(readOnly = true)
    public List<ExamenDto> lister() {
        return examenR.findAll().stream()
                .sorted(Comparator.comparing((Examen e) -> e.getDateExamen() == null ? LocalDate.MAX : e.getDateExamen())
                        .thenComparing(e -> e.getHeureDebut() == null ? LocalTime.MAX : e.getHeureDebut()))
                .map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ExamenDto trouver(Long id) {
        return toDto(charger(id));
    }

    /** Ce qui est déjà pris sur un créneau. */
    @Transactional(readOnly = true)
    public Disponibilites disponibilites(LocalDate date, LocalTime debut, LocalTime fin, Long exclure) {
        Set<Long> salles = new HashSet<>();
        Set<Long> classes = new HashSet<>();
        Set<Long> profs = new HashSet<>(indisponibles(date));
        for (Examen e : examenR.findByDateExamen(date)) {
            if (e.getId().equals(exclure) || !chevauche(e, debut, fin)) continue;
            e.getSalles().forEach(s -> salles.add(s.getId()));
            e.getClasses().forEach(c -> classes.add(c.getId()));
            e.getEnseignants().forEach(p -> profs.add(p.getId()));
        }
        return new Disponibilites(salles, classes, profs);
    }

    // ---------------- écriture ----------------

    /** Enregistre plusieurs examens d'un coup : tout est refusé si l'un d'eux pose problème. */
    @Transactional
    public List<ExamenDto> planifier(SessionPayload session) {
        if (session.examens() == null || session.examens().isEmpty()) {
            throw Erreurs.bad("Aucun examen à enregistrer");
        }
        List<Examen> crees = new ArrayList<>();
        for (ExamenPayload p : session.examens()) {
            crees.add(appliquer(new Examen(), p));
        }
        notifier(crees);
        return crees.stream().map(this::toDto).toList();
    }

    @Transactional
    public ExamenDto modifier(Long id, ExamenPayload p) {
        Examen e = appliquer(charger(id), p);
        notifier(List.of(e));
        return toDto(e);
    }

    @Transactional
    public void supprimer(Long id) {
        Examen e = charger(id);
        for (Matiere m : matiereR.findByExamen_Id(id)) {
            m.setExamen(null);
        }
        matiereR.flush();
        examenR.delete(e);
    }

    private Examen appliquer(Examen examen, ExamenPayload p) {
        if (p.matiereId() == null) throw Erreurs.bad("Matière manquante");
        Matiere matiere = matiereR.findById(p.matiereId()).orElseThrow(() -> Erreurs.bad("Matière introuvable"));
        String m = matiere.getNom() + " : ";

        if (matiere.getExamen() != null && !matiere.getExamen().getId().equals(examen.getId())) {
            throw Erreurs.conflit(m + "un examen est déjà programmé pour cette matière");
        }
        if (p.dateExamen() == null || p.heureDebut() == null || p.heureFin() == null) {
            throw Erreurs.bad(m + "choisissez la date, l'heure de début et l'heure de fin");
        }
        if (p.dateExamen().isBefore(LocalDate.now())) {
            throw Erreurs.bad(m + "la date est déjà passée");
        }
        if (!p.heureFin().isAfter(p.heureDebut())
                || p.heureDebut().isBefore(OUVERTURE) || p.heureFin().isAfter(FERMETURE)) {
            throw Erreurs.bad(m + "les examens se déroulent entre 08:30 et 18:00");
        }
        if (p.classes() == null || p.classes().isEmpty()) {
            throw Erreurs.bad(m + "aucune classe");
        }

        Disponibilites pris = disponibilites(p.dateExamen(), p.heureDebut(), p.heureFin(), examen.getId());
        Set<Long> classesVues = new HashSet<>();
        Set<Long> sallesVues = new HashSet<>();
        Set<Long> profsVus = new HashSet<>();
        List<ExamenGroupe> groupes = new ArrayList<>();

        for (ExamenPayload.ClasseSalle l : p.classes()) {
            if (l.classeId() == null || l.salleId() == null) {
                throw Erreurs.bad(m + "choisissez une salle pour chaque classe");
            }
            Classe c = classeR.findById(l.classeId()).orElseThrow(() -> Erreurs.bad("Classe introuvable"));
            Salle s = salleR.findById(l.salleId()).orElseThrow(() -> Erreurs.bad("Salle introuvable"));
            if (!memeFiliere(c, matiere)) {
                throw Erreurs.bad(m + "la classe " + c.getNom() + " n'étudie pas cette matière");
            }
            if (!classesVues.add(c.getId()) || pris.classesOccupees().contains(c.getId())) {
                throw Erreurs.conflit(m + "la classe " + c.getNom() + " a déjà un examen à ce moment");
            }
            if (!sallesVues.add(s.getId()) || pris.sallesOccupees().contains(s.getId())) {
                throw Erreurs.conflit(m + "la salle " + s.getNom() + " est déjà prise à ce moment");
            }
            if (etudiantR.countActifsParClasse(c.getId()) == 0) {
                throw Erreurs.conflit(m + "la classe " + c.getNom() + " n'a aucun étudiant validé");
            }
            ExamenGroupe g = new ExamenGroupe();
            g.setExamen(examen);
            g.setClasse(c);
            g.setSalle(s);
            g.setNumero(1);
            if (l.enseignantId() != null) {
                Enseignant prof = enseignantR.findById(l.enseignantId())
                        .orElseThrow(() -> Erreurs.bad("Enseignant introuvable"));
                if (!profsVus.add(prof.getId()) || pris.enseignantsOccupes().contains(prof.getId())) {
                    throw Erreurs.conflit(m + prof.getPrenom() + " " + prof.getNom() + " n'est pas disponible à ce moment");
                }
                g.setEnseignant(prof);
            }
            groupes.add(g);
        }

        // Surveillants automatiques : les moins chargés parmi les disponibles
        Map<Long, Integer> charge = new HashMap<>();
        examenR.findAll().forEach(e -> {
            if (e.getEnseignants() != null) e.getEnseignants().forEach(x -> charge.merge(x.getId(), 1, Integer::sum));
        });
        List<Enseignant> libres = new ArrayList<>(enseignantR.findAll().stream()
                .filter(x -> !pris.enseignantsOccupes().contains(x.getId()) && !profsVus.contains(x.getId()))
                .sorted(Comparator.comparingInt((Enseignant x) -> charge.getOrDefault(x.getId(), 0))
                        .thenComparing(Enseignant::getId))
                .toList());
        for (ExamenGroupe g : groupes) {
            if (g.getEnseignant() == null && !libres.isEmpty()) g.setEnseignant(libres.remove(0));
        }

        examen.setNom("Examen " + matiere.getNom());
        examen.setDateExamen(p.dateExamen());
        examen.setHeureDebut(p.heureDebut());
        examen.setHeurefin(p.heureFin());
        examen.setClasses(new HashSet<>(groupes.stream().map(ExamenGroupe::getClasse).toList()));
        examen.setSalles(new HashSet<>(groupes.stream().map(ExamenGroupe::getSalle).toList()));
        examen.setEnseignants(new HashSet<>(groupes.stream().map(ExamenGroupe::getEnseignant)
                .filter(Objects::nonNull).toList()));
        examen.getGroupes().clear();
        examen.getGroupes().addAll(groupes);
        examen.getAffectations().clear();
        for (ExamenGroupe g : groupes) {
            int place = 1;
            for (Etudiant etu : etudiantR.findActifsParClasse(g.getClasse().getId())) {
                examen.getAffectations().add(new Affectation(null, place++, etu, g.getSalle(), examen));
            }
            g.setEffectif(place - 1);
        }

        Examen sauve = examenR.saveAndFlush(examen);
        for (Matiere ancienne : matiereR.findByExamen_Id(sauve.getId())) {
            if (!ancienne.getId().equals(matiere.getId())) ancienne.setExamen(null);
        }
        matiere.setExamen(sauve);
        matiereR.saveAndFlush(matiere);
        return sauve;
    }

    /**
     * À appeler quand un étudiant est ajouté, accepté ou change de classe : il perd les places
     * de son ancienne classe et reçoit une place dans les examens à venir de la nouvelle.
     */
    @Transactional
    public void synchroniserPlaces(Etudiant etu) {
        Long classeId = etu.getClasse() == null || EtudiantService.EN_ATTENTE.equals(etu.getStatutCompte())
                ? null : etu.getClasse().getId();
        for (Examen e : examenR.findByDateExamenGreaterThanEqual(LocalDate.now())) {
            ExamenGroupe g = e.getGroupes().stream()
                    .filter(x -> x.getClasse().getId().equals(classeId)).findFirst().orElse(null);
            Affectation mienne = e.getAffectations().stream()
                    .filter(a -> a.getEtudiant().getId().equals(etu.getId())).findFirst().orElse(null);
            if (mienne != null && (g == null || !mienne.getSalle().getId().equals(g.getSalle().getId()))) {
                e.getAffectations().remove(mienne);
                if (etu.getAffectations() != null) etu.getAffectations().remove(mienne);
                mienne = null;
            }
            if (g != null && mienne == null) {
                int max = e.getAffectations().stream()
                        .filter(a -> a.getSalle().getId().equals(g.getSalle().getId()))
                        .mapToInt(Affectation::getNumeroPlace).max().orElse(0);
                e.getAffectations().add(new Affectation(null, max + 1, etu, g.getSalle(), e));
            }
            for (ExamenGroupe x : e.getGroupes()) {
                x.setEffectif((int) e.getAffectations().stream()
                        .filter(a -> a.getSalle().getId().equals(x.getSalle().getId())).count());
            }
        }
    }

    // ---------------- espaces ----------------

    @Transactional(readOnly = true)
    public List<ExamenEtudiantDto> examensDeLEtudiant(Long etudiantId) {
        Etudiant etu = etudiantR.findById(etudiantId).orElseThrow(() -> Erreurs.introuvable("Étudiant introuvable"));
        if (etu.getClasse() == null) return List.of();
        return examenR.findByClasses_Id(etu.getClasse().getId()).stream().map(e -> {
            Affectation a = e.getAffectations().stream()
                    .filter(x -> x.getEtudiant().getId().equals(etudiantId)).findFirst().orElse(null);
            return new ExamenEtudiantDto(e.getId(), nomMatiere(e), e.getDateExamen(), e.getHeureDebut(),
                    e.getHeurefin(), etu.getClasse().getNom(),
                    a == null ? null : a.getSalle().getNom(), a == null ? null : a.getNumeroPlace());
        }).sorted(Comparator.comparing(ExamenEtudiantDto::dateExamen).thenComparing(ExamenEtudiantDto::heureDebut))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SurveillanceDto> surveillancesDeLEnseignant(Long enseignantId) {
        List<SurveillanceDto> res = new ArrayList<>();
        for (Examen e : examenR.findByEnseignants_Id(enseignantId)) {
            for (ExamenGroupe g : e.getGroupes()) {
                if (g.getEnseignant() != null && g.getEnseignant().getId().equals(enseignantId)) {
                    res.add(new SurveillanceDto(e.getId(), nomMatiere(e), e.getDateExamen(), e.getHeureDebut(),
                            e.getHeurefin(), g.getSalle().getNom(), g.getClasse().getNom(), g.getEffectif()));
                }
            }
        }
        res.sort(Comparator.comparing(SurveillanceDto::dateExamen).thenComparing(SurveillanceDto::heureDebut));
        return res;
    }

    /** Quand l'admin accepte une indisponibilité : l'enseignant est remplacé sur les examens de ce jour. */
    @Transactional
    public void remplacerSurveillant(Long enseignantId, LocalDate date) {
        for (Examen e : examenR.findByDateExamen(date)) {
            for (ExamenGroupe g : e.getGroupes()) {
                if (g.getEnseignant() == null || !g.getEnseignant().getId().equals(enseignantId)) continue;
                Set<Long> pris = disponibilites(date, e.getHeureDebut(), e.getHeurefin(), e.getId())
                        .enseignantsOccupes();
                Set<Long> ici = new HashSet<>();
                e.getGroupes().forEach(x -> {
                    if (x.getEnseignant() != null) ici.add(x.getEnseignant().getId());
                });
                g.setEnseignant(enseignantR.findAll().stream()
                        .filter(x -> !x.getId().equals(enseignantId) && !pris.contains(x.getId()) && !ici.contains(x.getId()))
                        .findFirst().orElse(null));
            }
            e.getEnseignants().clear();
            e.getGroupes().forEach(x -> {
                if (x.getEnseignant() != null) e.getEnseignants().add(x.getEnseignant());
            });
        }
    }

    // ---------------- utilitaires ----------------

    private Set<Long> indisponibles(LocalDate date) {
        Set<Long> ids = new HashSet<>();
        demandeR.findByDateConcerneeAndTypeAndStatut(date, "INDISPONIBILITE", "ACCEPTEE")
                .forEach(d -> ids.add(d.getEnseignant().getId()));
        return ids;
    }

    /** Emails envoyés en arrière-plan, seulement si l'enregistrement a réussi. */
    private void notifier(List<Examen> examens) {
        Map<String, StringBuilder> messages = new LinkedHashMap<>();
        for (Examen e : examens) {
            String quand = nomMatiere(e) + " le " + e.getDateExamen() + " de " + e.getHeureDebut() + " à " + e.getHeurefin();
            for (Affectation a : e.getAffectations()) {
                ajouterLigne(messages, a.getEtudiant().getEmail(),
                        quand + " : salle " + a.getSalle().getNom() + ", place n° " + a.getNumeroPlace());
            }
            for (ExamenGroupe g : e.getGroupes()) {
                if (g.getEnseignant() != null) {
                    ajouterLigne(messages, g.getEnseignant().getEmail(),
                            quand + " : surveillance en salle " + g.getSalle().getNom() + ", classe " + g.getClasse().getNom());
                }
            }
        }
        Runnable envoi = () -> messages.forEach((email, texte) -> emailService.envoyerPlanning(email, texte.toString()));
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                new Thread(envoi, "envoi-planning").start();
            }
        });
    }

    private void ajouterLigne(Map<String, StringBuilder> m, String email, String ligne) {
        if (email != null) m.computeIfAbsent(email, k -> new StringBuilder()).append("- ").append(ligne).append('\n');
    }

    private Examen charger(Long id) {
        return examenR.findById(id).orElseThrow(() -> Erreurs.introuvable("Examen introuvable"));
    }

    private boolean chevauche(Examen e, LocalTime debut, LocalTime fin) {
        return e.getHeureDebut() != null && e.getHeurefin() != null
                && debut.isBefore(e.getHeurefin()) && e.getHeureDebut().isBefore(fin);
    }

    public static boolean memeFiliere(Classe c, Matiere m) {
        return Objects.equals(c.getDepartement(), m.getDepartement())
                && Objects.equals(c.getNiveau(), m.getNiveau())
                && (Referentiel.N1.equals(m.getNiveau()) || Objects.equals(c.getSection(), m.getSection()));
    }

    private Matiere matiere(Examen e) {
        return matiereR.findByExamen_Id(e.getId()).stream().findFirst().orElse(null);
    }

    private String nomMatiere(Examen e) {
        Matiere m = matiere(e);
        return m == null ? e.getNom() : m.getNom();
    }

    private ExamenDto toDto(Examen e) {
        Matiere m = matiere(e);
        List<ExamenDto.Ligne> lignes = e.getGroupes().stream()
                .sorted(Comparator.comparing((ExamenGroupe g) -> String.valueOf(g.getClasse().getNom())))
                .map(g -> new ExamenDto.Ligne(
                        g.getClasse().getId(), g.getClasse().getNom(),
                        g.getSalle().getId(), g.getSalle().getNom(),
                        g.getEnseignant() == null ? null : g.getEnseignant().getId(),
                        g.getEnseignant() == null ? null : g.getEnseignant().getPrenom() + " " + g.getEnseignant().getNom(),
                        e.getAffectations().stream()
                                .filter(a -> a.getSalle().getId().equals(g.getSalle().getId())).count()))
                .toList();
        return new ExamenDto(e.getId(), e.getNom(), e.getDateExamen(), e.getHeureDebut(), e.getHeurefin(),
                m == null ? null : m.getId(), m == null ? e.getNom() : m.getNom(),
                m == null ? null : m.getDepartement(), m == null ? null : m.getNiveau(),
                m == null ? null : m.getSection(), lignes);
    }
}
