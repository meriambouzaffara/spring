package tn.esprit.autoloc.autoloc.service.interfaces;

import tn.esprit.autoloc.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.autoloc.dto.VehiculeDTO;

import java.time.LocalDate;

public interface IAffectationService {

    ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom);

    VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);

    VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation);

    ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);

    ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO);
}
