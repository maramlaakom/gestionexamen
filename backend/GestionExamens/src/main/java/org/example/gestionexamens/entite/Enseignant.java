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
@ToString(exclude = "examens")
public class Enseignant extends Utilisateur {

    private String codeEnseignant;

    @JsonIgnore
    @ManyToMany(mappedBy = "enseignants")
    private Set<Examen> examens;
}
