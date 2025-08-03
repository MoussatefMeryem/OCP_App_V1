package com.ocp.maintenance_backend.dto;

public class UpdateInterventionStatusDTO {
    private String statut;
    private String rapport; // Rapport optionnel lors de la mise à jour

    // Constructeur par défaut
    public UpdateInterventionStatusDTO() {}

    // Constructeur avec paramètres
    public UpdateInterventionStatusDTO(String statut, String rapport) {
        this.statut = statut;
        this.rapport = rapport;
    }

    // Getters et Setters
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getRapport() { return rapport; }
    public void setRapport(String rapport) { this.rapport = rapport; }
} 