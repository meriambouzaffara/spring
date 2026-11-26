package tn.esprit.autoloc.autoloc.service.implementations;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.autoloc.domain.*;
import tn.esprit.autoloc.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.autoloc.repository.*;
import tn.esprit.autoloc.autoloc.service.interfaces.IAffectationService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
public class AffectationService implements IAffectationService {

    private final ReservationRepository reservationRepository;
    private final ClientRepository clientRepository;
    private final VehiculeRepository vehiculeRepository;
    private final EquipementRepository equipementRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final ContratRepository contratRepository;

    public AffectationService(ReservationRepository reservationRepository,
                              ClientRepository clientRepository,
                              VehiculeRepository vehiculeRepository,
                              EquipementRepository equipementRepository,
                              MaintenanceRepository maintenanceRepository,
                              ContratRepository contratRepository) {
        this.reservationRepository = reservationRepository;
        this.clientRepository = clientRepository;
        this.vehiculeRepository = vehiculeRepository;
        this.equipementRepository = equipementRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.contratRepository = contratRepository;
    }

    @Override
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {

        Reservation reservation = reservationRepository.findById(idReservation)
                .orElseThrow(() -> new RuntimeException("Réservation introuvable avec l'id : " + idReservation));

        Client client = clientRepository.findByNomAndPrenom(nom, prenom);
        if (client == null) {
            throw new RuntimeException("Client introuvable avec nom=" + nom + " et prénom=" + prenom);
        }

        reservation.setClient(client);
        reservationRepository.save(reservation);

        return toReservationResponseDTO(reservation);
    }

    @Override
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {

        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new RuntimeException("Véhicule introuvable avec l'id : " + idVehicule));

        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new RuntimeException("Équipement introuvable avec l'id : " + idEquipement));

        if (vehicule.getEquipements() == null) {
            vehicule.setEquipements(new ArrayList<>());
        }

        if (!vehicule.getEquipements().contains(equipement)) {
            vehicule.getEquipements().add(equipement);
        }

        vehiculeRepository.save(vehicule);

        return toVehiculeDTO(vehicule);
    }

    @Override
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {

        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation);
        if (vehicule == null) {
            throw new RuntimeException("Véhicule introuvable avec l'immatriculation : " + immatriculation);
        }

        Maintenance maintenance = new Maintenance();
        maintenance.setDescription(description);
        maintenance.setDateDebut(LocalDate.now());
        maintenance.setDateFin(LocalDate.now());
        maintenance.setVehicule(vehicule);

        maintenanceRepository.save(maintenance);

        if (vehicule.getMaintenances() == null) {
            vehicule.setMaintenances(new ArrayList<>());
        }
        vehicule.getMaintenances().add(maintenance);

        return toVehiculeDTO(vehicule);
    }

    @Override
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {

        Reservation reservation = reservationRepository.findFirstByContratIsNullOrderByIdReservationAsc();
        if (reservation == null) {
            throw new RuntimeException("Aucune réservation sans contrat trouvée");
        }

        BigDecimal montantTotal = BigDecimal.ZERO;
        if (reservation.getVehicule() != null && reservation.getVehicule().getTarifJournalier() != null) {
            long nbJours = ChronoUnit.DAYS.between(dateDebut, dateFin);
            if (nbJours <= 0) nbJours = 1;
            montantTotal = reservation.getVehicule().getTarifJournalier().multiply(BigDecimal.valueOf(nbJours));
        }

        Contrat contrat = new Contrat();
        contrat.setDateSignature(dateSignature);
        contrat.setMontantTotal(montantTotal);
        contrat.setValide(true);
        contrat.setReservation(reservation);

        contratRepository.save(contrat);

        return toContratDTO(contrat);
    }

    @Override
    @Transactional
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {

        Reservation reservation = new Reservation();
        reservation.setDateDebut(requestDTO.getDateDebutReservation());
        reservation.setDateFin(requestDTO.getDateFinReservation());
        reservation.setStatut(StatutReservation.valueOf(
                requestDTO.getStatut() != null ? requestDTO.getStatut() : "EN_ATTENTE"));

        if (requestDTO.getIdVehicule() != null) {
            Vehicule vehicule = vehiculeRepository.findById(requestDTO.getIdVehicule())
                    .orElseThrow(() -> new RuntimeException("Véhicule introuvable avec l'id : " + requestDTO.getIdVehicule()));
            reservation.setVehicule(vehicule);
        }

        if (requestDTO.getIdClient() != null) {
            Client client = clientRepository.findById(requestDTO.getIdClient())
                    .orElseThrow(() -> new RuntimeException("Client introuvable avec l'id : " + requestDTO.getIdClient()));
            reservation.setClient(client);
        }

        reservation = reservationRepository.save(reservation);

        BigDecimal montantTotal = requestDTO.getMontantTotal();
        if (montantTotal == null) {
            montantTotal = BigDecimal.ZERO;
        }

        Contrat contrat = new Contrat();
        contrat.setDateSignature(requestDTO.getDateSignature() != null
                ? requestDTO.getDateSignature() : LocalDate.now());
        contrat.setMontantTotal(montantTotal);
        contrat.setValide(true);
        contrat.setReservation(reservation);

        contratRepository.save(contrat);

        reservation.setContrat(contrat);

        return toReservationResponseDTO(reservation);
    }

    // ============================= Méthodes de mapping =============================

    private ReservationResponseDTO toReservationResponseDTO(Reservation reservation) {
        ReservationResponseDTO dto = new ReservationResponseDTO();
        dto.setIdReservation(reservation.getIdReservation());
        dto.setDateDebut(reservation.getDateDebut());
        dto.setDateFin(reservation.getDateFin());
        dto.setStatut(reservation.getStatut() != null ? reservation.getStatut().name() : null);

        if (reservation.getClient() != null) {
            dto.setNomClient(reservation.getClient().getNom());
            dto.setPrenomClient(reservation.getClient().getPrenom());
        }

        if (reservation.getContrat() != null) {
            dto.setIdContrat(reservation.getContrat().getIdContrat());
            dto.setDateSignatureContrat(reservation.getContrat().getDateSignature());
        }

        return dto;
    }

    private VehiculeDTO toVehiculeDTO(Vehicule vehicule) {
        VehiculeDTO dto = new VehiculeDTO();
        dto.setIdVehicule(vehicule.getIdVehicule());
        dto.setImmatriculation(vehicule.getImmatriculation());
        dto.setMarque(vehicule.getMarque());
        dto.setModele(vehicule.getModele());
        dto.setCategorie(vehicule.getCategorie() != null ? vehicule.getCategorie().name() : null);
        dto.setTarifJournalier(vehicule.getTarifJournalier());
        dto.setStatut(vehicule.getStatut() != null ? vehicule.getStatut().name() : null);

        if (vehicule.getEquipements() != null) {
            dto.setEquipements(vehicule.getEquipements().stream()
                    .map(Equipement::getLibelle)
                    .collect(Collectors.toList()));
        }

        if (vehicule.getMaintenances() != null) {
            dto.setMaintenanceDescriptions(vehicule.getMaintenances().stream()
                    .map(Maintenance::getDescription)
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    private ContratDTO toContratDTO(Contrat contrat) {
        ContratDTO dto = new ContratDTO();
        dto.setIdContrat(contrat.getIdContrat());
        dto.setDateSignature(contrat.getDateSignature());
        dto.setMontantTotal(contrat.getMontantTotal());
        dto.setValide(contrat.isValide());
        if (contrat.getReservation() != null) {
            dto.setIdReservation(contrat.getReservation().getIdReservation());
        }
        return dto;
    }
}
