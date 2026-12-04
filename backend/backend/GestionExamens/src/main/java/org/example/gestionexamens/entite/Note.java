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
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"id_etudiant", "id_matiere", "type"}))
public class Note {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Double valeur;
    private String type;
    private LocalDateTime datePublication;
    @ManyToOne @JoinColumn(name = "id_etudiant")
    private Etudiant etudiant;
    @ManyToOne @JoinColumn(name = "id_matiere")
    private Matiere matiere;
    @ManyToOne @JoinColumn(name = "id_enseignant")
    private Enseignant enseignant;
}
