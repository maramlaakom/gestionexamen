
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
@ToString(exclude = {"examens", "affectations"})
public class Salle implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    private Integer capacite;

    @JsonIgnore
    @ManyToMany(mappedBy = "salles")
    private Set<Examen> examens;

    @JsonIgnore
    @OneToMany(mappedBy = "salle", cascade = CascadeType.ALL)
    private Set<Affectation> affectations;
}
