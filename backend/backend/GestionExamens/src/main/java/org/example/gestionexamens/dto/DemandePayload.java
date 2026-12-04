package org.example.gestionexamens.dto;

import java.time.LocalDate;

public record DemandePayload(String type, LocalDate dateConcernee, String message) {}
