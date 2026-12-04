package org.example.gestionexamens.Controller;

import org.example.gestionexamens.dto.*;
import org.example.gestionexamens.service.PlanificationService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/examens")
public class ExamenController {

    private final PlanificationService service;

    public ExamenController(PlanificationService service) {
        this.service = service;
    }

    @GetMapping
    public List<ExamenDto> lister() { return service.lister(); }

    @GetMapping("/{id}")
    public ExamenDto chercher(@PathVariable Long id) { return service.trouver(id); }

    @GetMapping("/disponibilites")
    public Disponibilites disponibilites(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime fin,
            @RequestParam(required = false) Long exclure) {
        return service.disponibilites(date, debut, fin, exclure);
    }

    @PostMapping("/session")
    public List<ExamenDto> planifier(@RequestBody SessionPayload session) { return service.planifier(session); }

    @PutMapping("/{id}")
    public ExamenDto modifier(@PathVariable Long id, @RequestBody ExamenPayload p) { return service.modifier(id, p); }

    @DeleteMapping("/{id}")
    public void supprimer(@PathVariable Long id) { service.supprimer(id); }
}
