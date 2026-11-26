package tn.esprit.autoloc.autoloc.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.autoloc.domain.Contrat;
import tn.esprit.autoloc.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.autoloc.repository.ContratRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@Slf4j
public class ContratSchedulerService {

    private final ContratRepository contratRepository;

    public ContratSchedulerService(ContratRepository contratRepository) {
        this.contratRepository = contratRepository;
    }


    @Scheduled(cron = "0 * * * * *")
    public void identifierContratsProchesEcheance() {

        LocalDate aujourd_hui = LocalDate.now();
        LocalDate dans48h = aujourd_hui.plusDays(2);

        log.info("=== [ContratScheduler] Vérification des contrats arrivant à échéance avant le {} ===", dans48h);

        // Récupérer les contrats valides dont la dateFin de la réservation associée
        // est comprise entre aujourd'hui et dans 48h
        List<Contrat> contratsProchesEcheance = contratRepository
                .findContratsArrivantAEcheance(aujourd_hui, dans48h, StatutReservation.TERMINEE);

        if (contratsProchesEcheance.isEmpty()) {
            log.info("[ContratScheduler] Aucun contrat arrivant à échéance sous 48h.");
        } else {
            log.warn("[ContratScheduler] {} contrat(s) arrivant à échéance sous 48h :", contratsProchesEcheance.size());

            for (Contrat contrat : contratsProchesEcheance) {
                log.warn("  - Contrat #{} | Signé le {} | Montant: {} | Réservation #{} | Fin location: {}",
                        contrat.getIdContrat(),
                        contrat.getDateSignature(),
                        contrat.getMontantTotal(),
                        contrat.getReservation() != null ? contrat.getReservation().getIdReservation() : "N/A",
                        contrat.getReservation() != null ? contrat.getReservation().getDateFin() : "N/A"
                );
            }
        }
    }
}
