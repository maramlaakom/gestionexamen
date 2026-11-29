package org.example.gestionexamens.entite;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString(exclude = {"matieres", "classes", "enseignants", "salles", "groupes", "affectations"})
public class Examen implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private LocalDate dateExamen;

    private LocalTime heureDebut;
    private LocalTime heurefin;

    @ManyToMany
    @JoinTable(
            name = "examen_classe",
            joinColumns = @JoinColumn(name = "id_examen"),
            inverseJoinColumns = @JoinColumn(name = "id_classe")
    )
    private Set<Classe> classes;

    @ManyToMany
    @JoinTable(
            name = "examen_enseignant",
            joinColumns = @JoinColumn(name = "id_examen"),
            inverseJoinColumns = @JoinColumn(name = "id_enseignant")
    )
    private Set<Enseignant> enseignants;

    @ManyToMany
    @JoinTable(
            name = "examen_salle",
            joinColumns = @JoinColumn(name = "id_examen"),
            inverseJoinColumns = @JoinColumn(name = "id_salle")
    )
    private Set<Salle> salles;
    @JsonIgnore
    @OneToMany(mappedBy = "examen", cascade = CascadeType.ALL)
    private Set<Matiere> matieres;

    @JsonIgnore
    @OneToMany(mappedBy = "examen", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ExamenGroupe> groupes = new HashSet<>();

    /** Place de chaque étudiant (salle + numéro). Supprimées avec l'examen. */
    @JsonIgnore
    @OneToMany(mappedBy = "examen", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Affectation> affectations = new HashSet<>();
    @JsonIgnore

    @ManyToOne
    @JoinColumn(name = "id_admin")
    private Administrateur admin;
}