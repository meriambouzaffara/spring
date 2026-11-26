package tn.esprit.autoloc.autoloc.service;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.autoloc.domain.Reservation;
import tn.esprit.autoloc.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.autoloc.domain.Vehicule;
import tn.esprit.autoloc.autoloc.repository.ReservationRepository;
import tn.esprit.autoloc.autoloc.repository.VehiculeRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@Slf4j
public class VehiculeSchedulerService {

    private final ReservationRepository reservationRepository;
    private final VehiculeRepository vehiculeRepository;

    public VehiculeSchedulerService(ReservationRepository reservationRepository,
                                    VehiculeRepository vehiculeRepository) {
        this.reservationRepository = reservationRepository;
        this.vehiculeRepository = vehiculeRepository;
    }

    @Scheduled(cron = "0 * * * * *")
    @Transactional
    public void libererVehiculesFinDeLocation() {

        LocalDate aujourd_hui = LocalDate.now();

        log.info("=== [VehiculeScheduler] Libération des véhicules en fin de location ({}) ===", aujourd_hui);

        // Trouver les réservations confirmées dont la dateFin est <= hier (location terminée)
        List<Reservation> reservationsTerminees = reservationRepository
                .findByStatutAndDateFinBefore(StatutReservation.CONFIRMEE, aujourd_hui);

        if (reservationsTerminees.isEmpty()) {
            log.info("[VehiculeScheduler] Aucune location à clôturer aujourd'hui.");
            return;
        }

        log.info("[VehiculeScheduler] {} réservation(s) à clôturer.", reservationsTerminees.size());

        for (Reservation reservation : reservationsTerminees) {

            reservation.setStatut(StatutReservation.TERMINEE);
            reservationRepository.save(reservation);

            Vehicule vehicule = reservation.getVehicule();
            if (vehicule != null && vehicule.getStatut() == StatutVehicule.LOUE) {
                vehicule.setStatut(StatutVehicule.DISPONIBLE);
                vehiculeRepository.save(vehicule);

                log.info("  - Réservation #{} TERMINÉE | Véhicule {} ({} {}) remis DISPONIBLE",
                        reservation.getIdReservation(),
                        vehicule.getImmatriculation(),
                        vehicule.getMarque(),
                        vehicule.getModele()
                );
            } else {
                log.info("  - Réservation #{} TERMINÉE (pas de véhicule à libérer)",
                        reservation.getIdReservation());
            }
        }

        log.info("[VehiculeScheduler] Traitement terminé. {} location(s) clôturée(s).", reservationsTerminees.size());
    }
}
