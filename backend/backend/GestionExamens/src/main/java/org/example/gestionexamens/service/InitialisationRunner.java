package org.example.gestionexamens.service;

import org.example.gestionexamens.config.Referentiel;
import org.example.gestionexamens.entite.*;
import org.example.gestionexamens.repository.*;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

/** Au démarrage : adapte les anciennes classes et ajoute des données de base (salles, matières d'exemple). */
@Component
public class InitialisationRunner implements ApplicationRunner {

    private final ClasseRepository classeR;
    private final SalleRepository salleR;
    private final MatiereRepository matiereR;

    public InitialisationRunner(ClasseRepository classeR, SalleRepository salleR, MatiereRepository matiereR) {
        this.classeR = classeR;
        this.salleR = salleR;
        this.matiereR = matiereR;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        adapterAnciennesClasses();
        if (salleR.count() == 0) {
            for (String nom : List.of("A1", "A2", "A3", "A4", "B1", "B2", "B3", "B4", "Amphi 1", "Amphi 2")) {
                Salle s = new Salle();
                s.setNom(nom);
                salleR.save(s);
            }
        }
        if (matiereR.findAll().stream().allMatch(m -> m.getDepartement() == null)) {
            matieresExemple();
        }
    }

    /** Avant, "departement" contenait la section (ex : DSI) et "niveau" un texte libre (ex : 3). */
    private void adapterAnciennesClasses() {
        for (Classe c : classeR.findAll()) {
            String ancien = c.getDepartement() == null ? "" : c.getDepartement().trim();
            String section = c.getSection();
            for (Map.Entry<String, List<String>> d : Referentiel.SECTIONS.entrySet()) {
                for (String s : d.getValue()) {
                    if (s.equalsIgnoreCase(ancien)) {
                        c.setDepartement(d.getKey());
                        section = s;
                    }
                }
            }
            String niveau = c.getNiveau() == null ? "" : c.getNiveau();
            String chiffre = niveau.replaceAll("[^123]", "");
            if (!chiffre.isEmpty()) {
                c.setNiveau(List.of(Referentiel.N1, Referentiel.N2, Referentiel.N3).get(chiffre.charAt(0) - '1'));
            }
            c.setSection(Referentiel.N1.equals(c.getNiveau()) ? null : section);
        }
    }

    private void matieresExemple() {
        ajouter(Referentiel.N1, null, "Algorithmique", "Architecture des ordinateurs", "Réseaux informatiques", "Anglais technique");
        ajouter(Referentiel.N2, "DSI", "Programmation Java", "Bases de données", "Développement Web");
        ajouter(Referentiel.N3, "DSI", "Frameworks Web", "Développement mobile", "Conception UI/UX");
        ajouter(Referentiel.N2, "RSI", "Routage et commutation", "Administration Linux", "Services réseaux");
        ajouter(Referentiel.N3, "RSI", "Sécurité des réseaux", "Virtualisation et Cloud");
        ajouter(Referentiel.N2, "SEM", "Microcontrôleurs", "Systèmes embarqués");
        ajouter(Referentiel.N3, "SEM", "Internet des objets", "Systèmes temps réel");
    }

    private void ajouter(String niveau, String section, String... noms) {
        for (String nom : noms) {
            Matiere m = new Matiere();
            m.setNom(nom);
            m.setSemestre("Semestre 1");
            m.setCofficient(2);
            m.setDepartement(Referentiel.INFO);
            m.setNiveau(niveau);
            m.setSection(section);
            matiereR.save(m);
        }
    }
}
