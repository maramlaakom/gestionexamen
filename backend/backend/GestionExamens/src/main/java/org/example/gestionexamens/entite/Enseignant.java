package org.example.gestionexamens.entite;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.util.Set;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString(exclude = {"examens", "classes"})
public class Enseignant extends Utilisateur {

    private String codeEnseignant;

    /** Classes dans lesquelles il enseigne. */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "enseignant_classe",
            joinColumns = @JoinColumn(name = "id_enseignant"),
            inverseJoinColumns = @JoinColumn(name = "id_classe"))
    private java.util.Set<Classe> classes = new java.util.HashSet<>();

    @JsonIgnore
    @ManyToMany(mappedBy = "enseignants")
    private Set<Examen> examens;
}
