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
/** Code remis par l'administration : un enseignant en a besoin pour créer son compte. */
public class CodeAcces {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String code;
    private boolean utilise;
    private String utilisePar;
    private LocalDateTime creeLe = LocalDateTime.now();
}
