package org.example.gestionexamens.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Au démarrage : génère les places des examens créés avant l'ajout des numéros de place. */
@Component
public class PlacesRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(PlacesRunner.class);

    private final PlanificationService planification;

    public PlacesRunner(PlanificationService planification) {
        this.planification = planification;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            int n = planification.completerPlaces();
            if (n > 0) {
                log.info("Places générées pour {} examen(s) existant(s)", n);
            }
        } catch (Exception e) {
            log.error("Impossible de générer les places des anciens examens : {}", e.getMessage());
        }
    }
}
