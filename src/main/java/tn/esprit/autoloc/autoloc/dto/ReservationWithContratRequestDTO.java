package tn.esprit.autoloc.autoloc.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ReservationWithContratRequestDTO {

    // Champs Reservation
    private LocalDate dateDebutReservation;
    private LocalDate dateFinReservation;
    private String statut;
    private Long idVehicule;
    private Long idClient;

    // Champs Contrat
    private LocalDate dateSignature;
    private BigDecimal montantTotal;

    public ReservationWithContratRequestDTO() {
    }

    // --- Getters & Setters ---

    public LocalDate getDateDebutReservation() {
        return dateDebutReservation;
    }

    public void setDateDebutReservation(LocalDate dateDebutReservation) {
        this.dateDebutReservation = dateDebutReservation;
    }

    public LocalDate getDateFinReservation() {
        return dateFinReservation;
    }

    public void setDateFinReservation(LocalDate dateFinReservation) {
        this.dateFinReservation = dateFinReservation;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public Long getIdVehicule() {
        return idVehicule;
    }

    public void setIdVehicule(Long idVehicule) {
        this.idVehicule = idVehicule;
    }

    public Long getIdClient() {
        return idClient;
    }

    public void setIdClient(Long idClient) {
        this.idClient = idClient;
    }

    public LocalDate getDateSignature() {
        return dateSignature;
    }

    public void setDateSignature(LocalDate dateSignature) {
        this.dateSignature = dateSignature;
    }

    public BigDecimal getMontantTotal() {
        return montantTotal;
    }

    public void setMontantTotal(BigDecimal montantTotal) {
        this.montantTotal = montantTotal;
    }
}
