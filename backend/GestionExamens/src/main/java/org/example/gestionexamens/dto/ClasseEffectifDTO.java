package org.example.gestionexamens.dto;
import org.example.gestionexamens.entite.Classe;

public record ClasseEffectifDTO(
        Classe classe,
        long nombreEtudiants
) {
}