package org.example.gestionexamens.entite;

import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity
@Getter
@Setter
public class Administrateur extends Utilisateur {
    @OneToMany(mappedBy = "admin")
    private Set<Examen> examens;
}
