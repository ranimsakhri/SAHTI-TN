package tn.sahti.backend.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Tâches périodiques de l'accompagnement : clôture des rendez-vous passés et rappels (notifications). */
@Component
@RequiredArgsConstructor
public class AccompagnementScheduler {

    private static final Logger log = LoggerFactory.getLogger(AccompagnementScheduler.class);

    private final RendezVousService rendezVousService;

    @Scheduled(initialDelay = 30_000, fixedDelay = 3_600_000)
    public void tacheHoraire() {
        try {
            int termines = rendezVousService.cloturerTermines();
            int rappels = rendezVousService.envoyerRappels();
            if (termines > 0 || rappels > 0) {
                log.info("Rendez-vous : {} terminé(s), {} rappel(s) envoyé(s)", termines, rappels);
            }
        } catch (Exception e) {
            log.warn("Tâche rendez-vous en échec : {}", e.getMessage());
        }
    }
}
