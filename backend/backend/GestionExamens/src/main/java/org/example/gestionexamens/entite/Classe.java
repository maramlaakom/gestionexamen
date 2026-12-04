package org.example.gestionexamens.entite;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;
import java.util.Set;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString(exclude = {"etudiants", "examens"})
public class Classe implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String niveau;
    private String departement;
    /** Section (DSI, RSI...) ; vide en 1ère année. */
    private String section;
    private int nbe ;
    private String nom;

    @JsonIgnore
    @OneToMany(mappedBy = "classe")
    private Set<Etudiant> etudiants;

    @JsonIgnore
    @ManyToMany(mappedBy = "classes")
    private Set<Examen> examens;
}