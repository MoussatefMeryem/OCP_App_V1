package com.ocp.maintenance_backend.dto;

import java.time.LocalDateTime;

public class TechnicianInterventionDTO {
    private Long id;
    private String machineName;
    private String description;
    private String lieu;
    private String urgence;
    private String statut;
    private LocalDateTime datePrevue;
    private String estimatedDuration;
    private String rapport;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private Long machineId;
    private Long technicienId;

    // Constructeur par défaut
    public TechnicianInterventionDTO() {}

    // Constructeur avec paramètres
    public TechnicianInterventionDTO(Long id, String machineName, String description, String lieu, 
                                   String urgence, String statut, LocalDateTime datePrevue, 
                                   String estimatedDuration, String rapport, LocalDateTime dateDebut, 
                                   LocalDateTime dateFin, Long machineId, Long technicienId) {
        this.id = id;
        this.machineName = machineName;
        this.description = description;
        this.lieu = lieu;
        this.urgence = urgence;
        this.statut = statut;
        this.datePrevue = datePrevue;
        this.estimatedDuration = estimatedDuration;
        this.rapport = rapport;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.machineId = machineId;
        this.technicienId = technicienId;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMachineName() { return machineName; }
    public void setMachineName(String machineName) { this.machineName = machineName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLieu() { return lieu; }
    public void setLieu(String lieu) { this.lieu = lieu; }

    public String getUrgence() { return urgence; }
    public void setUrgence(String urgence) { this.urgence = urgence; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public LocalDateTime getDatePrevue() { return datePrevue; }
    public void setDatePrevue(LocalDateTime datePrevue) { this.datePrevue = datePrevue; }

    public String getEstimatedDuration() { return estimatedDuration; }
    public void setEstimatedDuration(String estimatedDuration) { this.estimatedDuration = estimatedDuration; }

    public String getRapport() { return rapport; }
    public void setRapport(String rapport) { this.rapport = rapport; }

    public LocalDateTime getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDateTime dateDebut) { this.dateDebut = dateDebut; }

    public LocalDateTime getDateFin() { return dateFin; }
    public void setDateFin(LocalDateTime dateFin) { this.dateFin = dateFin; }

    public Long getMachineId() { return machineId; }
    public void setMachineId(Long machineId) { this.machineId = machineId; }

    public Long getTechnicienId() { return technicienId; }
    public void setTechnicienId(Long technicienId) { this.technicienId = technicienId; }
} 