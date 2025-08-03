package com.ocp.maintenance_backend.controller;

import com.ocp.maintenance_backend.dto.TechnicianInterventionDTO;
import com.ocp.maintenance_backend.dto.UpdateInterventionStatusDTO;
import com.ocp.maintenance_backend.entity.Intervention;
import com.ocp.maintenance_backend.service.InterventionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/technician")
@CrossOrigin(origins = "*")
public class TechnicianController {

    @Autowired
    private InterventionService interventionService;

    /**
     * Récupère toutes les interventions d'un technicien
     */
    @GetMapping("/{technicianId}/interventions")
    public ResponseEntity<List<TechnicianInterventionDTO>> getTechnicianInterventions(@PathVariable Long technicianId) {
        List<TechnicianInterventionDTO> interventions = interventionService.getInterventionsByTechnician(technicianId);
        return ResponseEntity.ok(interventions);
    }

    /**
     * Récupère les interventions d'un technicien par statut
     */
    @GetMapping("/{technicianId}/interventions/status/{status}")
    public ResponseEntity<List<TechnicianInterventionDTO>> getTechnicianInterventionsByStatus(
            @PathVariable Long technicianId, 
            @PathVariable String status) {
        List<TechnicianInterventionDTO> interventions = interventionService.getInterventionsByTechnicianAndStatus(technicianId, status);
        return ResponseEntity.ok(interventions);
    }

    /**
     * Récupère les interventions d'un technicien par urgence
     */
    @GetMapping("/{technicianId}/interventions/urgency/{urgency}")
    public ResponseEntity<List<TechnicianInterventionDTO>> getTechnicianInterventionsByUrgency(
            @PathVariable Long technicianId, 
            @PathVariable String urgency) {
        List<TechnicianInterventionDTO> interventions = interventionService.getInterventionsByTechnicianAndUrgency(technicianId, urgency);
        return ResponseEntity.ok(interventions);
    }

    /**
     * Récupère les interventions d'un technicien pour une date donnée
     */
    @GetMapping("/{technicianId}/interventions/date/{date}")
    public ResponseEntity<List<TechnicianInterventionDTO>> getTechnicianInterventionsByDate(
            @PathVariable Long technicianId, 
            @PathVariable String date) {
        try {
            LocalDateTime dateTime = LocalDateTime.parse(date + "T00:00:00", DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            List<TechnicianInterventionDTO> interventions = interventionService.getInterventionsByTechnicianAndDate(technicianId, dateTime);
            return ResponseEntity.ok(interventions);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Récupère l'historique des interventions terminées d'un technicien
     */
    @GetMapping("/{technicianId}/interventions/completed")
    public ResponseEntity<List<TechnicianInterventionDTO>> getTechnicianCompletedInterventions(@PathVariable Long technicianId) {
        List<TechnicianInterventionDTO> interventions = interventionService.getCompletedInterventionsByTechnician(technicianId);
        return ResponseEntity.ok(interventions);
    }

    /**
     * Met à jour le statut d'une intervention
     */
    @PutMapping("/interventions/{interventionId}/status")
    public ResponseEntity<Intervention> updateInterventionStatus(
            @PathVariable Long interventionId, 
            @RequestBody UpdateInterventionStatusDTO dto) {
        return interventionService.updateInterventionStatus(interventionId, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Ajoute un rapport à une intervention
     */
    @PutMapping("/interventions/{interventionId}/report")
    public ResponseEntity<Intervention> addReportToIntervention(
            @PathVariable Long interventionId, 
            @RequestBody String rapport) {
        return interventionService.addReportToIntervention(interventionId, rapport)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Récupère les statistiques d'un technicien
     */
    @GetMapping("/{technicianId}/statistics")
    public ResponseEntity<InterventionService.TechnicianStatisticsDTO> getTechnicianStatistics(@PathVariable Long technicianId) {
        InterventionService.TechnicianStatisticsDTO statistics = interventionService.getTechnicianStatistics(technicianId);
        return ResponseEntity.ok(statistics);
    }

    /**
     * Récupère les interventions urgentes d'un technicien
     */
    @GetMapping("/{technicianId}/interventions/urgent")
    public ResponseEntity<List<TechnicianInterventionDTO>> getTechnicianUrgentInterventions(@PathVariable Long technicianId) {
        List<TechnicianInterventionDTO> interventions = interventionService.getInterventionsByTechnicianAndUrgency(technicianId, "Haute");
        return ResponseEntity.ok(interventions);
    }

    /**
     * Récupère les interventions d'aujourd'hui d'un technicien
     */
    @GetMapping("/{technicianId}/interventions/today")
    public ResponseEntity<List<TechnicianInterventionDTO>> getTechnicianTodayInterventions(@PathVariable Long technicianId) {
        LocalDateTime today = LocalDateTime.now();
        List<TechnicianInterventionDTO> interventions = interventionService.getInterventionsByTechnicianAndDate(technicianId, today);
        return ResponseEntity.ok(interventions);
    }

    /**
     * Récupère le planning d'un technicien pour la semaine
     */
    @GetMapping("/{technicianId}/planning/week")
    public ResponseEntity<List<TechnicianInterventionDTO>> getTechnicianWeekPlanning(@PathVariable Long technicianId) {
        // Pour simplifier, on récupère toutes les interventions du technicien
        // Dans une vraie implémentation, on filtrerait par semaine
        List<TechnicianInterventionDTO> interventions = interventionService.getInterventionsByTechnician(technicianId);
        return ResponseEntity.ok(interventions);
    }
} 