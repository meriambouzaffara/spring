package tn.esprit.autoloc.autoloc.dto;

import java.math.BigDecimal;
import java.util.List;

public class VehiculeDTO {

    private Long idVehicule;
    private String immatriculation;
    private String marque;
    private String modele;
    private String categorie;
    private BigDecimal tarifJournalier;
    private String statut;
    private List<String> equipements;
    private List<String> maintenanceDescriptions;

    public VehiculeDTO() {
    }

    // --- Getters & Setters ---

    public Long getIdVehicule() {
        return idVehicule;
    }

    public void setIdVehicule(Long idVehicule) {
        this.idVehicule = idVehicule;
    }

    public String getImmatriculation() {
        return immatriculation;
    }

    public void setImmatriculation(String immatriculation) {
        this.immatriculation = immatriculation;
    }

    public String getMarque() {
        return marque;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public String getModele() {
        return modele;
    }

    public void setModele(String modele) {
        this.modele = modele;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public BigDecimal getTarifJournalier() {
        return tarifJournalier;
    }

    public void setTarifJournalier(BigDecimal tarifJournalier) {
        this.tarifJournalier = tarifJournalier;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public List<String> getEquipements() {
        return equipements;
    }

    public void setEquipements(List<String> equipements) {
        this.equipements = equipements;
    }

    public List<String> getMaintenanceDescriptions() {
        return maintenanceDescriptions;
    }

    public void setMaintenanceDescriptions(List<String> maintenanceDescriptions) {
        this.maintenanceDescriptions = maintenanceDescriptions;
    }
}
