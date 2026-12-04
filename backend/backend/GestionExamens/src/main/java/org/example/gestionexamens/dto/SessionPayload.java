package org.example.gestionexamens.dto;

import java.util.List;

public record SessionPayload(List<ExamenPayload> examens) {}
