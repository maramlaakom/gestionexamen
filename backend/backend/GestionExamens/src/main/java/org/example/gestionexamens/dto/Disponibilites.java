package org.example.gestionexamens.dto;

import java.util.Set;

public record Disponibilites(
        Set<Long> sallesOccupees,
        Set<Long> classesOccupees,
        Set<Long> enseignantsOccupes) {}
