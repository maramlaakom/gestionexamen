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
@ToString(exclude = {"classe", "affectations"})
public class Etudiant extends Utilisateur {

    private String statutCompte;
    private Integer numeroInscription;

    @ManyToOne
    @JoinColumn(name = "id_classe")
    private Classe classe;
    @JsonIgnore
    @OneToMany(mappedBy = "etudiant", cascade = CascadeType.ALL)
    private Set<Affectation> affectations;
}
