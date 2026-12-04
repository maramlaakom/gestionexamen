package org.example.gestionexamens.entite;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
/** Message d'un enseignant à l'admin (ex : indisponible pour surveiller un jour donné). */
public class Demande {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String type;
    private LocalDate dateConcernee;
    @Column(length = 1000)
    private String message;
    private String statut;
    @Column(length = 1000)
    private String reponse;
    private LocalDateTime dateEnvoi;
    @ManyToOne @JoinColumn(name = "id_enseignant")
    private Enseignant enseignant;
}
