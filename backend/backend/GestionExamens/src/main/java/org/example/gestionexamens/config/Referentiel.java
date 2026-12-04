package org.example.gestionexamens.config;

import java.util.*;

/**
 * Département -> niveau -> sections. La 1ère année est un tronc commun (aucune section).
 * Modifiez ce fichier pour l'adapter à votre établissement.
 */
public final class Referentiel {

    public static final String N1 = "1ère année";
    public static final String N2 = "2ème année";
    public static final String N3 = "3ème année";
    public static final String INFO = "Technologies de l'Informatique";

    public static final Map<String, List<String>> SECTIONS = new LinkedHashMap<>();

    static {
        SECTIONS.put(INFO, List.of("DSI", "RSI", "SEM"));
        SECTIONS.put("Génie Électrique", List.of("Électronique Industrielle", "Électricité Industrielle"));
        SECTIONS.put("Génie Mécanique", List.of("Mécatronique", "Maintenance Industrielle"));
        SECTIONS.put("Génie Civil", List.of("Bâtiment", "Ponts et Chaussées"));
        SECTIONS.put("Sciences Économiques et Gestion", List.of("Comptabilité et Finance", "Management", "Marketing"));
    }

    public record Niveau(String nom, List<String> sections) {}
    public record Departement(String nom, List<Niveau> niveaux) {}

    public static List<Departement> arbre() {
        return SECTIONS.entrySet().stream()
                .map(e -> new Departement(e.getKey(), List.of(
                        new Niveau(N1, List.of()),
                        new Niveau(N2, e.getValue()),
                        new Niveau(N3, e.getValue()))))
                .toList();
    }

    /** Vérifie la combinaison et renvoie la section normalisée (null en 1ère année). */
    public static String verifier(String departement, String niveau, String section) {
        List<String> sections = SECTIONS.get(departement);
        if (sections == null) throw Erreurs.bad("Veuillez choisir un département");
        if (N1.equals(niveau)) return null;
        if (!N2.equals(niveau) && !N3.equals(niveau)) throw Erreurs.bad("Veuillez choisir un niveau");
        if (section == null || !sections.contains(section)) throw Erreurs.bad("Veuillez choisir une section");
        return section;
    }

    private Referentiel() {}
}
