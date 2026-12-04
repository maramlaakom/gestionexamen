
package org.example.gestionexamens.entite;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString(exclude = "examen")
public class Matiere implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String semestre;
    private long cofficient;

    private String departement;
    private String niveau;
    /** Vide en 1ère année. */
    private String section;
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "id_examen")
    private Examen examen;
}
