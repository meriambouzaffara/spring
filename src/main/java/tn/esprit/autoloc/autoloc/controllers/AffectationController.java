package tn.esprit.autoloc.autoloc.controllers;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.autoloc.service.interfaces.IAffectationService;

import java.time.LocalDate;

@RestController
@RequestMapping("/affectation")
public class AffectationController {

    private final IAffectationService affectationService;

    public AffectationController(IAffectationService affectationService) {
        this.affectationService = affectationService;
    }

    // 1. Affecter une réservation à un client (par nom et prénom)
    @PutMapping("/reservation-client/{idReservation}")
    public ReservationResponseDTO affecterReservationAClient(
            @PathVariable Long idReservation,
            @RequestParam String nom,
            @RequestParam String prenom) {

        return affectationService.affecterReservationAClient(idReservation, nom, prenom);
    }

    // 2. Affecter un équipement à un véhicule
    @PutMapping("/vehicule-equipement/{idVehicule}/{idEquipement}")
    public VehiculeDTO affecterVehiculeAEquipement(
            @PathVariable Long idVehicule,
            @PathVariable Long idEquipement) {

        return affectationService.affecterVehiculeAEquipement(idVehicule, idEquipement);
    }

    // 3. Créer une maintenance et l'associer à un véhicule par immatriculation
    @PostMapping("/maintenance-vehicule")
    public VehiculeDTO affecterMaintenanceAvehicule(
            @RequestParam String description,
            @RequestParam String immatriculation) {

        return affectationService.affecterMaintenanceAvehicule(description, immatriculation);
    }

    // 4. Créer un contrat et l'associer à une réservation (sans id réservation)
    @PostMapping("/contrat-reservation")
    public ContratDTO affecterContratAReservation(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {

        return affectationService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }

    // 5. Créer une réservation et son contrat associé en une seule opération
    @PostMapping("/reservation-contrat")
    public ReservationResponseDTO creerReservationEtContratAssocie(
            @RequestBody ReservationWithContratRequestDTO requestDTO) {

        return affectationService.creerReservationEtContratAssocie(requestDTO);
    }
}
