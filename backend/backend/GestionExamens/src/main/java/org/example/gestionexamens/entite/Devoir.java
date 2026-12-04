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
/** Sujet PDF envoyé par un enseignant à l'administration pour impression. */
public class Devoir {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String titre;
    private String type;
    private String commentaire;
    private String nomFichier;
    @JsonIgnore
    @Lob @Basic(fetch = FetchType.LAZY)
    @Column(length = 16777215)
    private byte[] contenu;
    private String statut;
    private LocalDateTime dateEnvoi;
    @ManyToOne @JoinColumn(name = "id_enseignant")
    private Enseignant enseignant;
    @ManyToOne @JoinColumn(name = "id_matiere")
    private Matiere matiere;
    @ManyToOne @JoinColumn(name = "id_classe")
    private Classe classe;
}
