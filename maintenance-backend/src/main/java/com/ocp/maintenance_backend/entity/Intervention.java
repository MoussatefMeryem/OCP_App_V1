package com.ocp.maintenance_backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "interventions")
public class Intervention {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "machine_id", nullable = false)
    private Machine machine;

    @ManyToOne
    @JoinColumn(name = "technicien_id")
    private User technicien;

    private String description;
    private String urgence;
    private String statut;
    
    // Nouveaux champs pour les fonctionnalités technicien
    private String rapport; // Rapport d'intervention du technicien
    private LocalDateTime dateDebut; // Date de début de l'intervention
    private LocalDateTime dateFin; // Date de fin de l'intervention
    private LocalDateTime datePrevue; // Date prévue pour l'intervention
    private String lieu; // Lieu de l'intervention
    private String estimatedDuration; // Durée estimée

    // Getters & setters existants
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Machine getMachine() { return machine; }
    public void setMachine(Machine machine) { this.machine = machine; }

    public User getTechnicien() { return technicien; }
    public void setTechnicien(User technicien) { this.technicien = technicien; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getUrgence() { return urgence; }
    public void setUrgence(String urgence) { this.urgence = urgence; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    
    // Nouveaux getters & setters
    public String getRapport() { return rapport; }
    public void setRapport(String rapport) { this.rapport = rapport; }
    
    public LocalDateTime getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDateTime dateDebut) { this.dateDebut = dateDebut; }
    
    public LocalDateTime getDateFin() { return dateFin; }
    public void setDateFin(LocalDateTime dateFin) { this.dateFin = dateFin; }
    
    public LocalDateTime getDatePrevue() { return datePrevue; }
    public void setDatePrevue(LocalDateTime datePrevue) { this.datePrevue = datePrevue; }
    
    public String getLieu() { return lieu; }
    public void setLieu(String lieu) { this.lieu = lieu; }
    
    public String getEstimatedDuration() { return estimatedDuration; }
    public void setEstimatedDuration(String estimatedDuration) { this.estimatedDuration = estimatedDuration; }
} 