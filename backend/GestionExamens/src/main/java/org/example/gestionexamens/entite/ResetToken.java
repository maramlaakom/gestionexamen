package org.example.gestionexamens.entite;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Jeton de réinitialisation de mot de passe (on ne stocke que son empreinte SHA-256). */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResetToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String tokenHash;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_utilisateur")
    private Utilisateur utilisateur;

    private LocalDateTime expiration;

    private boolean utilise;
}
