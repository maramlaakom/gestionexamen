package org.example.gestionexamens.entite;

import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString(exclude = {"etudiant", "salle", "examen"})
public class Affectation implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer numeroPlace;

    @ManyToOne
    @JoinColumn(name = "id_etudiant")
    private Etudiant etudiant;

    @ManyToOne
    @JoinColumn(name = "id_salle")
    private Salle salle;

    /** Un étudiant a une place PAR examen (salle + numéro de place). */
    @ManyToOne
    @JoinColumn(name = "id_examen")
    private Examen examen;
}
