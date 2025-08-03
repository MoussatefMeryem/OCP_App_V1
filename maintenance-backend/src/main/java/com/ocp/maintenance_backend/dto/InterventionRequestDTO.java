package com.ocp.maintenance_backend.dto;

public class InterventionRequestDTO {
    private Long machineId;
    private Long technicienId; // Peut être null
    private String description;
    private String urgence;
    private String statut;

    public Long getMachineId() { return machineId; }
    public void setMachineId(Long machineId) { this.machineId = machineId; }

    public Long getTechnicienId() { return technicienId; }
    public void setTechnicienId(Long technicienId) { this.technicienId = technicienId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getUrgence() { return urgence; }
    public void setUrgence(String urgence) { this.urgence = urgence; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
} 