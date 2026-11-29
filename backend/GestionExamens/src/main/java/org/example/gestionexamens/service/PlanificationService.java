
package org.example.gestionexamens.service;

import org.example.gestionexamens.dto.ExamenDto;
import org.example.gestionexamens.dto.ExamenEtudiantDto;
import org.example.gestionexamens.dto.ExamenRequest;
import org.example.gestionexamens.dto.SurveillanceDto;
import org.example.gestionexamens.dto.GroupeDto;
import org.example.gestionexamens.entite.*;
import org.example.gestionexamens.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PlanificationService {

    public static final LocalTime OUVERTURE = LocalTime.of(8, 30);
    public static final LocalTime FERMETURE = LocalTime.of(18, 0);
    public static final int PAS_MINUTES = 30;
    public static final int DUREE_DEFAUT = 120;

    // Au-delà, on n'essaie plus toutes les combinaisons de salles (2^n devient trop lourd)
    private static final int MAX_SALLES_EXHAUSTIF = 12;

    private final ExamenRepository examenR;
    private final MatiereRepository matiereR;
    private final ClasseRepository classeR;
    private final SalleRepository salleR;
    private final EnseignantRepository enseignantR;
    private final EtudiantRepository etudiantR;

    public PlanificationService(
            ExamenRepository examenR,
            MatiereRepository matiereR,
            ClasseRepository classeR,
            SalleRepository salleR,
            EnseignantRepository enseignantR,
            EtudiantRepository etudiantR) {

        this.examenR = examenR;
        this.matiereR = matiereR;
        this.classeR = classeR;
        this.salleR = salleR;
        this.enseignantR = enseignantR;
        this.etudiantR = etudiantR;
    }

    // ------------------------------------------------------------------
    // TYPES INTERNES
    // ------------------------------------------------------------------

    private record OccSalle(long salleId, String dept, int effectif) {}

    private static class Contexte {

        final Map<Long, String> classesOccupees = new HashMap<>();

        final List<OccSalle> salles = new ArrayList<>();

        final Set<Long> profsOccupes = new HashSet<>();

        final Map<Long, String> profMessage = new HashMap<>();
    }

    private record Placement(
            Classe classe,
            Salle salle,
            Enseignant enseignant,
            int numero,
            int effectif) {}

    private enum Cause {
        CLASSE,
        SALLE,
        ENSEIGNANT
    }

    private static class Allocation {

        List<Placement> placements;

        Cause cause;

        String detail;
    }

    private static class ResultatProposition {

        LocalTime debut;

        LocalTime fin;

        List<Placement> placements;
    }

    // ------------------------------------------------------------------
    // API PUBLIQUE
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public ExamenRequest proposer(ExamenRequest req, Long excludeId) {

        ResultatProposition r = calculerProposition(req, excludeId);

        return new ExamenRequest(
                req.nom(),
                req.matiereId(),
                req.dateExamen(),
                r.debut,
                r.fin,
                (int) Duration.between(r.debut, r.fin).toMinutes(),
                req.classeIds(),
                toGroupeDtos(r.placements)
        );
    }

    @Transactional
    public ExamenDto ajouter(ExamenRequest req) {

        return appliquer(new Examen(), req, null);
    }

    @Transactional
    public ExamenDto modifier(Long id, ExamenRequest req) {

        Examen e = examenR.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Examen introuvable"
                ));

        return appliquer(e, req, id);
    }

    @Transactional(readOnly = true)
    public List<ExamenDto> lister() {

        return examenR.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ExamenDto trouver(Long id) {

        return toDto(
                examenR.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Examen introuvable"
                        ))
        );
    }

    // ------------------------------------------------------------------
    // ENREGISTREMENT
    // ------------------------------------------------------------------

    private ExamenDto appliquer(
            Examen examen,
            ExamenRequest req,
            Long excludeId) {

        if (req.matiereId() == null) {
            throw bad("Veuillez choisir une matière");
        }

        if (req.dateExamen() == null) {
            throw bad("Veuillez choisir la date de l'examen");
        }

        Matiere matiere = matiereR.findById(req.matiereId())
                .orElseThrow(() -> bad("Matière introuvable"));

        if (matiere.getExamen() != null
                && !Objects.equals(matiere.getExamen().getId(), excludeId)) {

            throw conflit(
                    "Cette matière a déjà un examen programmé (\""
                            + matiere.getExamen().getNom() + "\")"
            );
        }

        List<Placement> placements;

        LocalTime debut;
        LocalTime fin;

        if (req.groupes() == null || req.groupes().isEmpty()) {

            ResultatProposition r =
                    calculerProposition(req, excludeId);

            placements = r.placements;
            debut = r.debut;
            fin = r.fin;

        } else {

            debut = req.heureDebut();
            fin = req.heureFin();

            validerHoraire(debut, fin);

            placements = resoudreGroupes(req);

            verifierMemeFiliere(
                    placements.stream()
                            .map(Placement::classe)
                            .collect(Collectors.toList())
            );

            Contexte ctx = charger(
                    req.dateExamen(),
                    debut,
                    fin,
                    excludeId
            );

            verifier(placements, ctx);
        }

        examen.setNom(
                req.nom() == null || req.nom().isBlank()
                        ? "Examen " + matiere.getNom()
                        : req.nom().trim()
        );

        examen.setDateExamen(req.dateExamen());
        examen.setHeureDebut(debut);
        examen.setHeurefin(fin);

        examen.setClasses(
                placements.stream()
                        .map(Placement::classe)
                        .collect(Collectors.toCollection(HashSet::new))
        );

        examen.setSalles(
                placements.stream()
                        .map(Placement::salle)
                        .collect(Collectors.toCollection(HashSet::new))
        );

        examen.setEnseignants(
                placements.stream()
                        .map(Placement::enseignant)
                        .collect(Collectors.toCollection(HashSet::new))
        );

        if (examen.getGroupes() == null) {
            examen.setGroupes(new HashSet<>());
        }

        examen.getGroupes().clear();

        for (Placement p : placements) {

            ExamenGroupe g = new ExamenGroupe();

            g.setExamen(examen);
            g.setClasse(p.classe());
            g.setSalle(p.salle());
            g.setEnseignant(p.enseignant());
            g.setNumero(p.numero());
            g.setEffectif(p.effectif());

            examen.getGroupes().add(g);
        }

        // Chaque étudiant reçoit sa salle et un numéro de place unique
        genererPlaces(examen, placements, excludeId, true);

        examen.setMatieres(null);

        Examen sauvegarde = examenR.save(examen);

        if (excludeId != null) {

            for (Matiere m : matiereR.findByExamen_Id(excludeId)) {

                if (!m.getId().equals(matiere.getId())) {

                    m.setExamen(null);

                    matiereR.save(m);
                }
            }
        }

        matiere.setExamen(sauvegarde);

        matiereR.save(matiere);

        return toDto(sauvegarde, matiere);
    }

    // ------------------------------------------------------------------
    // PROPOSITION AUTOMATIQUE
    // ------------------------------------------------------------------

    private ResultatProposition calculerProposition(
            ExamenRequest req,
            Long excludeId) {

        if (req.dateExamen() == null) {
            throw bad("Veuillez choisir la date de l'examen");
        }

        if (req.classeIds() == null || req.classeIds().isEmpty()) {
            throw bad("Veuillez choisir au moins une classe");
        }

        List<Classe> classes = chargerClasses(req.classeIds());

        Map<Long, Integer> effectifs = new HashMap<>();

        for (Classe c : classes) {

            int n = (int) etudiantR.countActifsParClasse(c.getId());

            if (n == 0) {
                throw conflit(
                        "La classe " + c.getNom()
                                + " n'a aucun étudiant inscrit"
                );
            }

            effectifs.put(c.getId(), n);
        }

        // Les classes d'un même examen doivent avoir le même niveau et le même tawjih
        verifierMemeFiliere(classes);

        // Chaque classe doit être répartie sur au moins deux salles
        for (Classe c : classes) {
            if (effectifs.get(c.getId()) < 2) {
                throw conflit(
                        "La classe " + c.getNom()
                                + " n'a qu'un seul étudiant : impossible de la répartir sur deux salles"
                );
            }
        }

        int duree = dureeDemandee(req);

        List<LocalTime> debuts = new ArrayList<>();

        if (req.heureDebut() != null) {

            debuts.add(req.heureDebut());

        } else {

            long fenetre = Duration.between(
                    OUVERTURE,
                    FERMETURE
            ).toMinutes();

            if (duree > fenetre) {
                throw bad(
                        "La durée dépasse la plage horaire de la journée"
                );
            }

            for (
                    LocalTime t = OUVERTURE;
                    !t.plusMinutes(duree).isAfter(FERMETURE);
                    t = t.plusMinutes(PAS_MINUTES)
            ) {
                debuts.add(t);
            }
        }

        List<Salle> salles = salleR.findAll();

        List<Enseignant> profs = enseignantR.findAll();

        if (salles.isEmpty()) {
            throw conflit("Aucune salle n'existe dans le système");
        }

        if (profs.isEmpty()) {
            throw conflit("Aucun enseignant n'existe dans le système");
        }

        long capaciteTotale = salles.stream()
                .mapToLong(x -> x.getCapacite() == null ? 0 : x.getCapacite())
                .sum();

        long totalEtudiants = effectifs.values().stream()
                .mapToLong(Integer::longValue)
                .sum();

        if (capaciteTotale < totalEtudiants) {
            throw conflit(
                    "Capacité insuffisante : " + totalEtudiants
                            + " étudiants pour " + capaciteTotale
                            + " places au total (toutes salles confondues)"
            );
        }

        Map<Long, Integer> charge = chargeEnseignants();

        Map<Cause, Integer> echecs = new EnumMap<>(Cause.class);

        Map<Cause, String> details = new EnumMap<>(Cause.class);

        for (LocalTime debut : debuts) {

            LocalTime fin =
                    req.heureDebut() != null
                            && req.heureFin() != null
                            && req.dureeMinutes() == null
                            ? req.heureFin()
                            : debut.plusMinutes(duree);

            validerHoraire(debut, fin);

            Contexte ctx = charger(
                    req.dateExamen(),
                    debut,
                    fin,
                    excludeId
            );

            Allocation a = allouer(
                    classes,
                    effectifs,
                    ctx,
                    salles,
                    profs,
                    charge
            );

            if (a.placements != null) {

                ResultatProposition r = new ResultatProposition();

                r.debut = debut;
                r.fin = fin;
                r.placements = a.placements;

                return r;
            }

            echecs.merge(a.cause, 1, Integer::sum);

            details.putIfAbsent(a.cause, a.detail);
        }

        if (echecs.isEmpty()) {
            throw conflit("Aucune proposition de planification possible");
        }

        Cause dominante = Collections.max(
                echecs.entrySet(),
                Map.Entry.comparingByValue()
        ).getKey();

        String quand = req.heureDebut() != null
                ? "à cette heure"
                : "sur tous les créneaux de cette date";

        throw conflit(
                "Impossible " + quand + " : "
                        + details.get(dominante)
        );
    }

    // ------------------------------------------------------------------
    // REPARTITION DES ETUDIANTS
    // ------------------------------------------------------------------

    private Map<Long, Integer> repartirEtudiants(
            List<Salle> salles,
            Map<Long, Integer> restant,
            int besoin) {

        Map<Long, Integer> resultat = new LinkedHashMap<>();

        for (Salle s : salles) {
            resultat.put(s.getId(), 0);
        }

        int nonPlaces = besoin;

        while (nonPlaces > 0) {

            int nbSallesActives = 0;

            for (Salle s : salles) {

                if (resultat.get(s.getId()) < restant.get(s.getId())) {
                    nbSallesActives++;
                }
            }

            if (nbSallesActives == 0) {
                return null;
            }

            int partage = (int) Math.ceil(
                    (double) nonPlaces / nbSallesActives
            );

            boolean changement = false;

            for (Salle s : salles) {

                int dejaPlaces = resultat.get(s.getId());

                int capacite = restant.get(s.getId());

                int disponible = capacite - dejaPlaces;

                if (disponible <= 0) {
                    continue;
                }

                int ajouter = Math.min(partage, disponible);

                ajouter = Math.min(ajouter, nonPlaces);

                if (ajouter > 0) {

                    resultat.put(
                            s.getId(),
                            dejaPlaces + ajouter
                    );

                    nonPlaces -= ajouter;

                    changement = true;
                }

                if (nonPlaces == 0) {
                    break;
                }
            }

            if (!changement) {
                return null;
            }
        }

        return resultat;
    }

    // ------------------------------------------------------------------
    // CHOISIR LA MEILLEURE COMBINAISON DE SALLES
    // ------------------------------------------------------------------

    private List<Salle> choisirSalles(
            List<Salle> candidates,
            Map<Long, Integer> restant,
            int besoin) {

        List<Salle> ordre = new ArrayList<>(candidates);

        ordre.sort(
                Comparator.comparingInt(
                        (Salle s) -> restant.get(s.getId())
                ).reversed()
        );

        List<Salle> meilleure = new ArrayList<>();

        double meilleurScore = Double.MAX_VALUE;

        int n = ordre.size();

        // Limiter la recherche exhaustive à un nombre raisonnable
        if (n > MAX_SALLES_EXHAUSTIF) {

            List<Salle> selection = new ArrayList<>();

            int capacite = 0;

            for (Salle s : ordre) {

                selection.add(s);

                capacite += restant.get(s.getId());

                if (selection.size() >= 2 && capacite >= besoin) {
                    break;
                }
            }

            if (selection.size() >= 2 && capacite >= besoin) {
                return selection;
            }

            return new ArrayList<>();
        }

        // Tester toutes les combinaisons possibles
        int nombreCombinaisons = 1 << n;

        for (int masque = 1; masque < nombreCombinaisons; masque++) {

            List<Salle> combinaison = new ArrayList<>();

            int capaciteTotale = 0;

            for (int i = 0; i < n; i++) {

                if ((masque & (1 << i)) != 0) {

                    Salle s = ordre.get(i);

                    combinaison.add(s);

                    capaciteTotale += restant.get(s.getId());
                }
            }

            if (combinaison.size() < 2) {
                continue;
            }

            if (capaciteTotale < besoin) {
                continue;
            }

            Map<Long, Integer> repartition =
                    repartirEtudiants(combinaison, restant, besoin);

            if (repartition == null) {
                continue;
            }

            // Calculer l'équilibre de la répartition
            double moyenne = (double) besoin / combinaison.size();

            double score = 0;

            for (Salle s : combinaison) {

                int effectif = repartition.get(s.getId());

                double difference = effectif - moyenne;

                score += difference * difference;
            }

            // Préférer moins de salles si l'équilibre est similaire
            score += combinaison.size() * 0.01;

            if (score < meilleurScore) {

                meilleurScore = score;

                meilleure = new ArrayList<>(combinaison);
            }
        }

        return meilleure;
    }

    // ------------------------------------------------------------------
    // ALLOCATION AUTOMATIQUE DES SALLES
    // ------------------------------------------------------------------

    private Allocation allouer(
            List<Classe> classes,
            Map<Long, Integer> effectifs,
            Contexte ctx,
            List<Salle> salles,
            List<Enseignant> profs,
            Map<Long, Integer> charge) {

        Allocation res = new Allocation();

        // 1. Une classe ne peut pas avoir deux examens qui se chevauchent.
        for (Classe c : classes) {
            if (ctx.classesOccupees.containsKey(c.getId())) {
                res.cause = Cause.CLASSE;
                res.detail = ctx.classesOccupees.get(c.getId());
                return res;
            }
        }

        // 2. Préparer la capacité restante et les départements déjà présents.
        Map<Long, Integer> restant = new HashMap<>();
        Map<Long, Set<String>> depts = new HashMap<>();

        for (Salle s : salles) {
            int capacite = s.getCapacite() == null ? 0 : s.getCapacite();
            Set<String> departements = new HashSet<>();

            for (OccSalle o : ctx.salles) {
                if (o.salleId() == s.getId().longValue()) {
                    capacite -= o.effectif();
                    departements.add(o.dept());
                }
            }

            restant.put(s.getId(), Math.max(0, capacite));
            depts.put(s.getId(), departements);
        }

        // Traiter d'abord les classes qui ont le plus d'étudiants.
        List<Classe> ordre = new ArrayList<>(classes);
        ordre.sort(Comparator.comparingInt(
                (Classe c) -> effectifs.get(c.getId())
        ).reversed());

        List<Placement> placements = new ArrayList<>();

        // IMPORTANT : recherche avec retour arrière (backtracking).
        // Le moteur essaie plusieurs combinaisons de salles pour une classe.
        // Ainsi, la première classe d'un département ne prend pas forcément
        // les salles qui empêcheraient une deuxième classe du même département.
        boolean possible = affecterClassesRecursif(
                ordre, 0, effectifs, salles, restant, depts, placements
        );

        if (!possible) {
            res.cause = Cause.SALLE;
            res.detail = "Impossible de répartir toutes les classes dans des salles "
                    + "compatibles : chaque classe doit utiliser au moins deux salles, "
                    + "et deux classes du même département ne peuvent pas partager "
                    + "une même salle.";
            return res;
        }

        // 3. Affecter un surveillant libre à chaque salle utilisée.
        Set<Long> sallesUtilisees = placements.stream()
                .map(p -> p.salle().getId())
                .collect(Collectors.toCollection(LinkedHashSet::new));

        List<Enseignant> libres = profs.stream()
                .filter(e -> !ctx.profsOccupes.contains(e.getId()))
                .sorted(Comparator.comparingInt(
                        (Enseignant e) -> charge.getOrDefault(e.getId(), 0)
                ).thenComparingLong(Enseignant::getId))
                .collect(Collectors.toList());

        if (libres.size() < sallesUtilisees.size()) {
            res.cause = Cause.ENSEIGNANT;
            res.detail = "Il faut " + sallesUtilisees.size()
                    + " surveillant(s), mais seulement " + libres.size()
                    + " enseignant(s) sont disponibles.";
            return res;
        }

        Map<Long, Enseignant> profParSalle = new HashMap<>();
        int i = 0;
        for (Long sid : sallesUtilisees) {
            profParSalle.put(sid, libres.get(i++));
        }

        // 4. Ajouter le surveillant à chaque groupe créé.
        List<Placement> finals = new ArrayList<>();
        for (Placement p : placements) {
            finals.add(new Placement(
                    p.classe(),
                    p.salle(),
                    profParSalle.get(p.salle().getId()),
                    p.numero(),
                    p.effectif()
            ));
        }

        finals.sort(Comparator.comparing(
                (Placement p) -> p.classe().getNom() == null
                        ? "" : p.classe().getNom()
        ).thenComparingInt(Placement::numero));

        res.placements = finals;
        return res;
    }

    /**
     * Essaie d'affecter toutes les classes sans bloquer inutilement les suivantes.
     * Une salle utilisée par un département devient interdite aux autres classes
     * de ce même département, mais reste utilisable par un autre département
     * si sa capacité restante le permet.
     */
    private boolean affecterClassesRecursif(
            List<Classe> classes,
            int index,
            Map<Long, Integer> effectifs,
            List<Salle> salles,
            Map<Long, Integer> restant,
            Map<Long, Set<String>> depts,
            List<Placement> placements) {

        if (index >= classes.size()) {
            return true;
        }

        Classe classe = classes.get(index);
        int besoin = effectifs.get(classe.getId());
        String departement = dept(classe);

        List<Salle> compatibles = new ArrayList<>();
        for (Salle salle : salles) {
            if (restant.getOrDefault(salle.getId(), 0) <= 0) {
                continue;
            }
            if (depts.get(salle.getId()).contains(departement)) {
                continue;
            }
            compatibles.add(salle);
        }

        if (compatibles.size() < 2) {
            return false;
        }

        // Pour un nombre raisonnable de salles, tester toutes les combinaisons.
        // Cela permet de revenir en arrière si une autre combinaison est
        // nécessaire pour placer une autre classe du même département.
        if (compatibles.size() > MAX_SALLES_EXHAUSTIF) {
            List<Salle> choisies = choisirSalles(compatibles, restant, besoin);
            return essayerCombinaison(
                    classes, index, effectifs, salles, restant, depts,
                    placements, classe, departement, besoin, choisies
            );
        }

        int n = compatibles.size();
        int limite = 1 << n;

        // On teste d'abord les combinaisons de 2 salles, puis 3, etc.
        for (int taille = 2; taille <= n; taille++) {
            for (int masque = 1; masque < limite; masque++) {
                if (Integer.bitCount(masque) != taille) {
                    continue;
                }

                List<Salle> choisies = new ArrayList<>();
                int capaciteTotale = 0;

                for (int i = 0; i < n; i++) {
                    if ((masque & (1 << i)) != 0) {
                        Salle salle = compatibles.get(i);
                        choisies.add(salle);
                        capaciteTotale += restant.get(salle.getId());
                    }
                }

                if (capaciteTotale < besoin) {
                    continue;
                }

                if (essayerCombinaison(
                        classes, index, effectifs, salles, restant, depts,
                        placements, classe, departement, besoin, choisies
                )) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean essayerCombinaison(
            List<Classe> classes,
            int index,
            Map<Long, Integer> effectifs,
            List<Salle> salles,
            Map<Long, Integer> restant,
            Map<Long, Set<String>> depts,
            List<Placement> placements,
            Classe classe,
            String departement,
            int besoin,
            List<Salle> choisies) {

        if (choisies == null || choisies.size() < 2) {
            return false;
        }

        Map<Long, Integer> repartition = repartirEtudiants(
                choisies, restant, besoin
        );
        if (repartition == null) {
            return false;
        }

        int sallesAvecEtudiants = 0;
        for (Salle salle : choisies) {
            if (repartition.getOrDefault(salle.getId(), 0) > 0) {
                sallesAvecEtudiants++;
            }
        }
        if (sallesAvecEtudiants < 2) {
            return false;
        }

        int ancienneTaille = placements.size();
        List<Salle> sallesAjoutees = new ArrayList<>();

        for (Salle salle : choisies) {
            int nombre = repartition.getOrDefault(salle.getId(), 0);
            if (nombre <= 0) {
                continue;
            }

            int numero = 1;
            for (int j = ancienneTaille; j < placements.size(); j++) {
                if (placements.get(j).classe().getId().equals(classe.getId())) {
                    numero++;
                }
            }

            placements.add(new Placement(
                    classe, salle, null, numero, nombre
            ));
            restant.merge(salle.getId(), -nombre, Integer::sum);
            depts.get(salle.getId()).add(departement);
            sallesAjoutees.add(salle);
        }

        if (affecterClassesRecursif(
                classes, index + 1, effectifs, salles,
                restant, depts, placements
        )) {
            return true;
        }

        // Échec pour une classe suivante : annuler cette combinaison.
        while (placements.size() > ancienneTaille) {
            placements.remove(placements.size() - 1);
        }
        for (Salle salle : sallesAjoutees) {
            int nombre = repartition.get(salle.getId());
            restant.merge(salle.getId(), nombre, Integer::sum);
            depts.get(salle.getId()).remove(departement);
        }

        return false;
    }

    // ------------------------------------------------------------------
    // VERIFICATION MANUELLE
    // ------------------------------------------------------------------

    private List<Placement> resoudreGroupes(ExamenRequest req) {

        List<Placement> pls = new ArrayList<>();

        Map<Long, Integer> numero = new HashMap<>();

        for (GroupeDto g : req.groupes()) {

            if (g.classeId() == null
                    || g.salleId() == null
                    || g.enseignantId() == null
                    || g.effectif() == null) {

                throw bad(
                        "Chaque groupe doit avoir une classe, une salle, "
                                + "un enseignant et un effectif"
                );
            }

            if (g.effectif() <= 0) {
                throw bad("L'effectif d'un groupe doit être positif");
            }

            Classe c = classeR.findById(g.classeId())
                    .orElseThrow(() ->
                            bad("Classe introuvable (id "
                                    + g.classeId() + ")")
                    );

            Salle s = salleR.findById(g.salleId())
                    .orElseThrow(() ->
                            bad("Salle introuvable (id "
                                    + g.salleId() + ")")
                    );

            Enseignant e = enseignantR.findById(g.enseignantId())
                    .orElseThrow(() ->
                            bad("Enseignant introuvable (id "
                                    + g.enseignantId() + ")")
                    );

            pls.add(
                    new Placement(
                            c,
                            s,
                            e,
                            numero.merge(
                                    c.getId(),
                                    1,
                                    Integer::sum
                            ),
                            g.effectif()
                    )
            );
        }

        return pls;
    }

    private void verifier(
            List<Placement> pls,
            Contexte ctx) {

        // 1. Vérifier que tous les étudiants sont répartis

        Map<Long, Integer> total = new LinkedHashMap<>();

        Map<Long, Classe> classes = new LinkedHashMap<>();

        for (Placement p : pls) {

            total.merge(
                    p.classe().getId(),
                    p.effectif(),
                    Integer::sum
            );

            classes.put(
                    p.classe().getId(),
                    p.classe()
            );
        }

        for (Long cid : total.keySet()) {

            Classe c = classes.get(cid);

            if (ctx.classesOccupees.containsKey(cid)) {

                throw conflit(
                        "La classe " + c.getNom()
                                + " : " + ctx.classesOccupees.get(cid)
                );
            }

            long n = etudiantR.countActifsParClasse(cid);

            if (total.get(cid).longValue() != n) {

                throw conflit(
                        "Classe " + c.getNom()
                                + " : " + total.get(cid)
                                + " étudiants répartis sur " + n
                                + ". Tous les étudiants doivent être placés."
                );
            }

            // Minimum deux salles par classe
            long nombreSalles = pls.stream()
                    .filter(p -> p.classe().getId().equals(cid))
                    .map(p -> p.salle().getId())
                    .distinct()
                    .count();

            if (nombreSalles < 2) {

                throw conflit(
                        "La classe " + c.getNom()
                                + " doit être répartie sur au moins deux salles."
                );
            }
        }
        for (int i = 0; i < pls.size(); i++) {

            Placement p = pls.get(i);

            Salle s = p.salle();

            String departement = dept(p.classe());

            int cap = s.getCapacite() == null
                    ? 0
                    : s.getCapacite();

            int utilise = p.effectif();

            for (OccSalle o : ctx.salles) {

                if (o.salleId() != s.getId().longValue()) {
                    continue;
                }

                if (o.dept().equals(departement)) {

                    throw conflit(
                            "Salle " + s.getNom()
                                    + " : un groupe du même tawjih ("
                                    + departement
                                    + ") a déjà un examen à cette heure."
                    );
                }

                utilise += o.effectif();
            }

            for (int j = 0; j < pls.size(); j++) {

                if (j == i) {
                    continue;
                }

                Placement q = pls.get(j);

                if (q.salle().getId().equals(s.getId())) {

                    if (dept(q.classe()).equals(departement)) {

                        throw conflit(
                                "Salle " + s.getNom()
                                        + " : les classes "
                                        + p.classe().getNom()
                                        + " et "
                                        + q.classe().getNom()
                                        + " ont le même tawjih ("
                                        + departement
                                        + ") et ne peuvent pas partager la salle."
                        );
                    }

                    utilise += q.effectif();
                }
            }

            if (utilise > cap) {

                throw conflit(
                        "Salle " + s.getNom()
                                + " : capacité dépassée ("
                                + utilise + " étudiants pour "
                                + cap + " places)"
                );
            }
        }

        // 3. Vérifier les enseignants

        Map<Long, Long> salleDuProf = new HashMap<>();

        for (Placement p : pls) {

            Long pid = p.enseignant().getId();

            String nom = p.enseignant().getNom()
                    + " " + p.enseignant().getPrenom();

            if (ctx.profsOccupes.contains(pid)) {

                throw conflit(
                        "L'enseignant " + nom + " : "
                                + ctx.profMessage.getOrDefault(
                                pid,
                                "surveille déjà un examen à cette heure"
                        )
                );
            }

            Long deja = salleDuProf.putIfAbsent(
                    pid,
                    p.salle().getId()
            );

            if (deja != null
                    && !deja.equals(p.salle().getId())) {

                throw conflit(
                        "L'enseignant " + nom
                                + " ne peut pas surveiller deux salles en même temps"
                );
            }
        }
    }

    // ------------------------------------------------------------------
    // OCCUPATION EXISTANTE
    // ------------------------------------------------------------------

    private Contexte charger(
            LocalDate date,
            LocalTime debut,
            LocalTime fin,
            Long excludeId) {

        Contexte ctx = new Contexte();

        for (Examen autre : examenR.findByDateExamen(date)) {

            if (excludeId != null
                    && excludeId.equals(autre.getId())) {
                continue;
            }

            if (autre.getHeureDebut() == null
                    || autre.getHeurefin() == null) {
                continue;
            }

            boolean chevauche =
                    debut.isBefore(autre.getHeurefin())
                            && autre.getHeureDebut().isBefore(fin);

            if (!chevauche) {
                continue;
            }

            String quand =
                    "a déjà l'examen \"" + autre.getNom()
                            + "\" de " + autre.getHeureDebut()
                            + " à " + autre.getHeurefin();

            if (autre.getClasses() != null) {

                for (Classe c : autre.getClasses()) {

                    ctx.classesOccupees.put(
                            c.getId(),
                            quand
                    );
                }
            }

            if (autre.getGroupes() != null
                    && !autre.getGroupes().isEmpty()) {

                for (ExamenGroupe g : autre.getGroupes()) {

                    ctx.salles.add(
                            new OccSalle(
                                    g.getSalle().getId(),
                                    dept(g.getClasse()),
                                    g.getEffectif() == null
                                            ? 0
                                            : g.getEffectif()
                            )
                    );

                    ctx.profsOccupes.add(
                            g.getEnseignant().getId()
                    );

                    ctx.profMessage.put(
                            g.getEnseignant().getId(),
                            "surveille déjà l'examen \""
                                    + autre.getNom()
                                    + "\" de "
                                    + autre.getHeureDebut()
                                    + " à "
                                    + autre.getHeurefin()
                    );
                }

            } else {

                // Ancien examen sans groupes :
                // ses salles sont considérées pleines

                String depts =
                        autre.getClasses() == null
                                ? "?"
                                : autre.getClasses()
                                .stream()
                                .map(this::dept)
                                .sorted()
                                .collect(Collectors.joining("+"));

                if (autre.getSalles() != null) {

                    for (Salle s : autre.getSalles()) {

                        ctx.salles.add(
                                new OccSalle(
                                        s.getId(),
                                        "legacy:" + depts,
                                        s.getCapacite() == null
                                                ? 0
                                                : s.getCapacite()
                                )
                        );
                    }
                }

                if (autre.getEnseignants() != null) {

                    for (Enseignant e : autre.getEnseignants()) {

                        ctx.profsOccupes.add(e.getId());

                        ctx.profMessage.put(
                                e.getId(),
                                "surveille déjà l'examen \""
                                        + autre.getNom() + "\""
                        );
                    }
                }
            }
        }

        return ctx;
    }
    private Map<Long, Integer> chargeEnseignants() {

        Map<Long, Integer> charge = new HashMap<>();

        for (Examen e : examenR.findAll()) {

            if (e.getEnseignants() != null) {

                for (Enseignant en : e.getEnseignants()) {

                    charge.merge(
                            en.getId(),
                            1,
                            Integer::sum
                    );
                }
            }
        }

        return charge;
    }

    // ------------------------------------------------------------------
    // UTILITAIRES
    // ------------------------------------------------------------------

    private int dureeDemandee(ExamenRequest req) {

        if (req.dureeMinutes() != null
                && req.dureeMinutes() > 0) {

            return req.dureeMinutes();
        }

        if (req.heureDebut() != null
                && req.heureFin() != null) {

            long d = Duration.between(
                    req.heureDebut(),
                    req.heureFin()
            ).toMinutes();

            if (d > 0) {
                return (int) d;
            }
        }

        return DUREE_DEFAUT;
    }

    private void validerHoraire(
            LocalTime debut,
            LocalTime fin) {

        if (debut == null
                || fin == null
                || !fin.isAfter(debut)) {

            throw bad(
                    "Heures invalides (l'heure de fin doit être après l'heure de début)"
            );
        }

        // Un examen ne peut pas commencer avant 08:30.
        if (debut.isBefore(OUVERTURE)) {
            throw bad(
                    "Horaire impossible : un examen ne peut pas commencer avant "
                            + OUVERTURE
            );
        }

        // Un examen doit obligatoirement se terminer au plus tard à 18:00.
        if (fin.isAfter(FERMETURE)) {
            throw bad(
                    "Horaire impossible : l'examen doit se terminer au plus tard à "
                            + FERMETURE
            );
        }
    }

    private List<Classe> chargerClasses(List<Long> ids) {

        List<Classe> res = new ArrayList<>();

        for (Long id : new LinkedHashSet<>(ids)) {

            res.add(
                    classeR.findById(id)
                            .orElseThrow(() ->
                                    bad("Classe introuvable (id " + id + ")")
                            )
            );
        }

        return res;
    }
    private String dept(Classe c) {

        String d = c.getDepartement();

        return d == null || d.isBlank()
                ? "classe-" + c.getId()
                : d.trim().toLowerCase();
    }

    private List<GroupeDto> toGroupeDtos(
            List<Placement> pls) {

        return pls.stream()
                .map(p -> new GroupeDto(
                        p.classe().getId(),
                        p.classe().getNom(),
                        p.classe().getDepartement(),
                        p.numero(),
                        p.effectif(),
                        p.salle().getId(),
                        p.salle().getNom(),
                        p.enseignant().getId(),
                        p.enseignant().getNom()
                                + " "
                                + p.enseignant().getPrenom()
                ))
                .collect(Collectors.toList());
    }

    private ExamenDto toDto(Examen e) {

        Matiere m = matiereR.findByExamen_Id(e.getId())
                .stream()
                .findFirst()
                .orElse(null);

        return toDto(e, m);
    }

    private ExamenDto toDto(
            Examen e,
            Matiere m) {

        List<ExamenDto.ClasseRef> classes =
                e.getClasses() == null
                        ? List.of()
                        : e.getClasses()
                        .stream()
                        .map(c -> new ExamenDto.ClasseRef(
                                c.getId(),
                                c.getNom(),
                                c.getNiveau(),
                                c.getDepartement()
                        ))
                        .sorted(
                                Comparator.comparing(
                                        c -> c.nom() == null
                                                ? ""
                                                : c.nom()
                                )
                        )
                        .collect(Collectors.toList());

        List<GroupeDto> groupes =
                e.getGroupes() == null
                        ? List.of()
                        : e.getGroupes()
                        .stream()
                        .sorted(
                                Comparator.comparing(
                                        (ExamenGroupe g) ->
                                                g.getClasse().getNom() == null
                                                        ? ""
                                                        : g.getClasse().getNom()
                                ).thenComparing(
                                        g -> g.getNumero() == null
                                                ? 0
                                                : g.getNumero()
                                )
                        )
                        .map(g -> new GroupeDto(
                                g.getClasse().getId(),
                                g.getClasse().getNom(),
                                g.getClasse().getDepartement(),
                                g.getNumero(),
                                g.getEffectif(),
                                g.getSalle().getId(),
                                g.getSalle().getNom(),
                                g.getEnseignant().getId(),
                                g.getEnseignant().getNom()
                                        + " "
                                        + g.getEnseignant().getPrenom()
                        ))
                        .collect(Collectors.toList());

        Integer duree =
                e.getHeureDebut() == null
                        || e.getHeurefin() == null
                        ? null
                        : (int) Duration.between(
                        e.getHeureDebut(),
                        e.getHeurefin()
                ).toMinutes();

        return new ExamenDto(
                e.getId(),
                e.getNom(),
                e.getDateExamen(),
                e.getHeureDebut(),
                e.getHeurefin(),
                duree,
                m == null ? null : m.getId(),
                m == null ? null : m.getNom(),
                m == null ? null : m.getSemestre(),
                classes,
                groupes
        );
    }

    // ------------------------------------------------------------------
    // REGLES SUPPLEMENTAIRES
    // ------------------------------------------------------------------

    /** Toutes les classes d'un même examen : même niveau et même tawjih (ex : DSI31 + DSI32). */
    private void verifierMemeFiliere(Collection<Classe> classes) {

        Classe ref = null;

        for (Classe c : classes) {

            if (ref == null) {
                ref = c;
                continue;
            }

            if (!norm(ref.getNiveau()).equals(norm(c.getNiveau()))
                    || !norm(ref.getDepartement()).equals(norm(c.getDepartement()))) {

                throw conflit(
                        "Les classes d'un même examen doivent avoir le même niveau et le même tawjih : "
                                + ref.getNom() + " (" + ref.getNiveau() + " / " + ref.getDepartement() + ") et "
                                + c.getNom() + " (" + c.getNiveau() + " / " + c.getDepartement() + ")"
                );
            }
        }
    }

    private String norm(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }

    @Transactional
    public void supprimer(Long id) {

        Examen e = examenR.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Examen introuvable"
                ));

        // Libérer la matière pour qu'elle puisse être reprogrammée
        List<Matiere> matieres = matiereR.findByExamen_Id(id);

        for (Matiere m : matieres) {
            m.setExamen(null);
        }

        matiereR.saveAll(matieres);
        matiereR.flush();

        examenR.delete(e);
    }

    // ------------------------------------------------------------------
    // PLACES DES ETUDIANTS (salle + numéro de place)
    // ------------------------------------------------------------------

    /**
     * Donne à chaque étudiant une salle et un numéro de place.
     *
     * - les étudiants d'une classe sont triés par numéro d'inscription puis répartis
     *   dans l'ordre sur les groupes de cette classe (groupe 1, groupe 2, ...) ;
     * - dans une salle, un numéro de place n'est jamais donné deux fois, même si la
     *   salle est partagée avec une autre classe ou avec un autre examen qui a lieu
     *   en même temps ;
     * - le numéro de place ne dépasse jamais la capacité de la salle.
     */
    private void genererPlaces(
            Examen examen,
            List<Placement> pls,
            Long excludeId,
            boolean strict) {

        // 1. Places déjà prises dans chaque salle par les examens qui se chevauchent
        Map<Long, Set<Integer>> prises = new HashMap<>();

        for (Examen autre : examenR.findByDateExamen(examen.getDateExamen())) {

            if (autre.getId() != null && autre.getId().equals(excludeId)) {
                continue;
            }

            if (autre.getId() != null && autre.getId().equals(examen.getId())) {
                continue;
            }

            if (autre.getHeureDebut() == null || autre.getHeurefin() == null) {
                continue;
            }

            boolean chevauche =
                    examen.getHeureDebut().isBefore(autre.getHeurefin())
                            && autre.getHeureDebut().isBefore(examen.getHeurefin());

            if (!chevauche) {
                continue;
            }

            if (autre.getAffectations() != null && !autre.getAffectations().isEmpty()) {

                for (Affectation a : autre.getAffectations()) {
                    if (a.getSalle() != null && a.getNumeroPlace() != null) {
                        prises.computeIfAbsent(a.getSalle().getId(), k -> new HashSet<>())
                                .add(a.getNumeroPlace());
                    }
                }

            } else if (autre.getGroupes() != null && !autre.getGroupes().isEmpty()) {

                // Ancien examen sans places enregistrées : on suppose les premières places prises
                Map<Long, Integer> parSalle = new HashMap<>();
                for (ExamenGroupe g : autre.getGroupes()) {
                    parSalle.merge(g.getSalle().getId(),
                            g.getEffectif() == null ? 0 : g.getEffectif(), Integer::sum);
                }
                for (Map.Entry<Long, Integer> en : parSalle.entrySet()) {
                    Set<Integer> set = prises.computeIfAbsent(en.getKey(), k -> new HashSet<>());
                    for (int i = 1; i <= en.getValue(); i++) {
                        set.add(i);
                    }
                }

            } else if (autre.getSalles() != null) {

                for (Salle sa : autre.getSalles()) {
                    Set<Integer> set = prises.computeIfAbsent(sa.getId(), k -> new HashSet<>());
                    int cap = sa.getCapacite() == null ? 0 : sa.getCapacite();
                    for (int i = 1; i <= cap; i++) {
                        set.add(i);
                    }
                }
            }
        }

        // 2. Attribution
        if (examen.getAffectations() == null) {
            examen.setAffectations(new HashSet<>());
        }

        examen.getAffectations().clear();

        Map<Long, List<Etudiant>> etudiants = new HashMap<>();
        Map<Long, Integer> curseurClasse = new HashMap<>();
        Map<Long, Integer> prochaineSalle = new HashMap<>();

        List<Placement> ordre = new ArrayList<>(pls);

        ordre.sort(Comparator
                .comparingLong((Placement p) -> p.classe().getId())
                .thenComparingInt(Placement::numero));

        for (Placement p : ordre) {

            List<Etudiant> liste = etudiants.computeIfAbsent(
                    p.classe().getId(),
                    id -> etudiantR.findActifsParClasse(id)
            );

            int debutListe = curseurClasse.getOrDefault(p.classe().getId(), 0);

            int cap = p.salle().getCapacite() == null ? 0 : p.salle().getCapacite();

            Set<Integer> deja = prises.computeIfAbsent(
                    p.salle().getId(),
                    k -> new HashSet<>()
            );

            int place = prochaineSalle.getOrDefault(p.salle().getId(), 1);

            int donnes = 0;

            while (donnes < p.effectif() && debutListe + donnes < liste.size()) {

                while (deja.contains(place)) {
                    place++;
                }

                if (strict && place > cap) {
                    throw conflit(
                            "Salle " + p.salle().getNom()
                                    + " : plus de place disponible (capacité " + cap + ")"
                    );
                }

                Affectation a = new Affectation();

                a.setExamen(examen);
                a.setEtudiant(liste.get(debutListe + donnes));
                a.setSalle(p.salle());
                a.setNumeroPlace(place);

                examen.getAffectations().add(a);

                deja.add(place);
                place++;
                donnes++;
            }

            curseurClasse.put(p.classe().getId(), debutListe + donnes);
            prochaineSalle.put(p.salle().getId(), place);
        }
    }

    /**
     * Au démarrage : les examens créés avant cette fonctionnalité n'ont pas de places.
     * On leur en génère pour que les étudiants voient leur salle et leur place.
     */
    @Transactional
    public int completerPlaces() {

        int n = 0;

        List<Examen> tous = examenR.findAll();

        tous.sort(Comparator
                .comparing((Examen e) -> e.getDateExamen() == null ? LocalDate.MIN : e.getDateExamen())
                .thenComparing(e -> e.getHeureDebut() == null ? LocalTime.MIN : e.getHeureDebut()));

        for (Examen e : tous) {

            boolean sansPlaces = e.getAffectations() == null || e.getAffectations().isEmpty();

            if (!sansPlaces
                    || e.getGroupes() == null || e.getGroupes().isEmpty()
                    || e.getDateExamen() == null
                    || e.getHeureDebut() == null || e.getHeurefin() == null) {
                continue;
            }

            List<Placement> pls = new ArrayList<>();

            for (ExamenGroupe g : e.getGroupes()) {
                pls.add(new Placement(
                        g.getClasse(),
                        g.getSalle(),
                        g.getEnseignant(),
                        g.getNumero() == null ? 1 : g.getNumero(),
                        g.getEffectif() == null ? 0 : g.getEffectif()
                ));
            }

            genererPlaces(e, pls, e.getId(), false);

            examenR.save(e);

            n++;
        }

        return n;
    }

    // ------------------------------------------------------------------
    // ESPACES ETUDIANT / ENSEIGNANT
    // ------------------------------------------------------------------

    /** Les examens d'un étudiant, avec SA salle et SA place. */
    @Transactional(readOnly = true)
    public List<ExamenEtudiantDto> examensDeLEtudiant(Long etudiantId) {

        Etudiant etu = etudiantR.findById(etudiantId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Étudiant introuvable"
                ));

        if (etu.getClasse() == null) {
            return List.of();
        }

        List<ExamenEtudiantDto> res = new ArrayList<>();

        for (Examen e : examenR.findByClasses_Id(etu.getClasse().getId())) {

            Affectation mienne = null;

            if (e.getAffectations() != null) {
                for (Affectation a : e.getAffectations()) {
                    if (a.getEtudiant() != null
                            && etudiantId.equals(a.getEtudiant().getId())) {
                        mienne = a;
                        break;
                    }
                }
            }

            Matiere m = matiereR.findByExamen_Id(e.getId())
                    .stream()
                    .findFirst()
                    .orElse(null);

            res.add(new ExamenEtudiantDto(
                    e.getId(),
                    m != null ? m.getNom() : e.getNom(),
                    e.getDateExamen(),
                    e.getHeureDebut(),
                    e.getHeurefin(),
                    mienne == null ? null : mienne.getSalle().getNom(),
                    mienne == null ? null : mienne.getNumeroPlace()
            ));
        }

        res.sort(Comparator
                .comparing((ExamenEtudiantDto d) -> d.dateExamen() == null ? LocalDate.MAX : d.dateExamen())
                .thenComparing(d -> d.heureDebut() == null ? LocalTime.MAX : d.heureDebut()));

        return res;
    }

    /** Les salles que surveille un enseignant. */
    @Transactional(readOnly = true)
    public List<SurveillanceDto> surveillancesDeLEnseignant(Long enseignantId) {

        enseignantR.findById(enseignantId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Enseignant introuvable"
                ));

        List<SurveillanceDto> res = new ArrayList<>();

        for (Examen e : examenR.findByEnseignants_Id(enseignantId)) {

            Matiere m = matiereR.findByExamen_Id(e.getId())
                    .stream()
                    .findFirst()
                    .orElse(null);

            String matiere = m != null ? m.getNom() : e.getNom();

            boolean aDesGroupes = false;

            if (e.getGroupes() != null) {

                // Une ligne par salle : on regroupe les classes qui partagent la salle
                Map<Long, List<ExamenGroupe>> parSalle = new LinkedHashMap<>();

                for (ExamenGroupe g : e.getGroupes()) {
                    if (g.getEnseignant() != null
                            && enseignantId.equals(g.getEnseignant().getId())) {
                        parSalle.computeIfAbsent(g.getSalle().getId(), k -> new ArrayList<>()).add(g);
                    }
                }

                for (List<ExamenGroupe> gs : parSalle.values()) {

                    aDesGroupes = true;

                    res.add(new SurveillanceDto(
                            e.getId(),
                            matiere,
                            e.getDateExamen(),
                            e.getHeureDebut(),
                            e.getHeurefin(),
                            gs.get(0).getSalle().getNom(),
                            gs.stream()
                                    .map(g -> g.getClasse().getNom())
                                    .distinct()
                                    .sorted()
                                    .collect(Collectors.joining(", ")),
                            gs.stream()
                                    .mapToInt(g -> g.getEffectif() == null ? 0 : g.getEffectif())
                                    .sum()
                    ));
                }
            }

            if (!aDesGroupes) {

                // Ancien examen sans groupes
                String salles = e.getSalles() == null ? "-" : e.getSalles().stream()
                        .map(Salle::getNom).sorted().collect(Collectors.joining(", "));

                String classes = e.getClasses() == null ? "-" : e.getClasses().stream()
                        .map(Classe::getNom).sorted().collect(Collectors.joining(", "));

                res.add(new SurveillanceDto(
                        e.getId(), matiere, e.getDateExamen(),
                        e.getHeureDebut(), e.getHeurefin(),
                        salles, classes, null
                ));
            }
        }

        res.sort(Comparator
                .comparing((SurveillanceDto d) -> d.dateExamen() == null ? LocalDate.MAX : d.dateExamen())
                .thenComparing(d -> d.heureDebut() == null ? LocalTime.MAX : d.heureDebut()));

        return res;
    }

    // ------------------------------------------------------------------
    // EXCEPTIONS
    // ------------------------------------------------------------------

    private ResponseStatusException bad(String msg) {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                msg
        );
    }

    private ResponseStatusException conflit(String msg) {

        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                msg
        );
    }
}
