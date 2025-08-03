package com.ocp.maintenance_backend.service;

import com.ocp.maintenance_backend.entity.Intervention;
import com.ocp.maintenance_backend.repository.InterventionRepository;
import com.ocp.maintenance_backend.dto.TechnicianInterventionDTO;
import com.ocp.maintenance_backend.dto.UpdateInterventionStatusDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import com.ocp.maintenance_backend.dto.InterventionRequestDTO;
import com.ocp.maintenance_backend.entity.Machine;
import com.ocp.maintenance_backend.entity.User;

@Service
public class InterventionService {

    @Autowired
    private InterventionRepository interventionRepository;

    public Intervention create(Intervention intervention) {
        return interventionRepository.save(intervention);
    }

    public List<Intervention> findAll() {
        return interventionRepository.findAll();
    }

    public Optional<Intervention> findById(Long id) {
        return interventionRepository.findById(id);
    }

    public Optional<Intervention> update(Long id, Machine machine, User technicien, InterventionRequestDTO dto) {
        return interventionRepository.findById(id).map(intervention -> {
            intervention.setMachine(machine);
            intervention.setTechnicien(technicien);
            intervention.setDescription(dto.getDescription());
            intervention.setUrgence(dto.getUrgence());
            intervention.setStatut(dto.getStatut());
            return interventionRepository.save(intervention);
        });
    }

    public boolean delete(Long id) {
        if (interventionRepository.existsById(id)) {
            interventionRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public long countAll() {
        return interventionRepository.count();
    }
    
    public long countByStatut(String statut) {
        return interventionRepository.findAll().stream().filter(i -> i.getStatut().equals(statut)).count();
    }
    
    public long countByTechnician(Long technicienId) {
        return interventionRepository.findAll().stream().filter(i -> i.getTechnicien() != null && i.getTechnicien().getId().equals(technicienId)).count();
    }
    
    public long countUnassigned() {
        return interventionRepository.findAll().stream().filter(i -> i.getTechnicien() == null).count();
    }
    
    public long countByMachine(Long machineId) {
        return interventionRepository.findAll().stream().filter(i -> i.getMachine() != null && i.getMachine().getId().equals(machineId)).count();
    }

    // ===== NOUVELLES MÉTHODES SPÉCIFIQUES AU TECHNICIEN =====

    /**
     * Récupère toutes les interventions assignées à un technicien
     */
    public List<TechnicianInterventionDTO> getInterventionsByTechnician(Long technicienId) {
        return interventionRepository.findAll().stream()
                .filter(i -> i.getTechnicien() != null && i.getTechnicien().getId().equals(technicienId))
                .map(this::convertToTechnicianDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les interventions d'un technicien par statut
     */
    public List<TechnicianInterventionDTO> getInterventionsByTechnicianAndStatus(Long technicienId, String statut) {
        return interventionRepository.findAll().stream()
                .filter(i -> i.getTechnicien() != null && i.getTechnicien().getId().equals(technicienId))
                .filter(i -> i.getStatut().equals(statut))
                .map(this::convertToTechnicianDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les interventions d'un technicien par urgence
     */
    public List<TechnicianInterventionDTO> getInterventionsByTechnicianAndUrgency(Long technicienId, String urgence) {
        return interventionRepository.findAll().stream()
                .filter(i -> i.getTechnicien() != null && i.getTechnicien().getId().equals(technicienId))
                .filter(i -> i.getUrgence().equals(urgence))
                .map(this::convertToTechnicianDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les interventions d'un technicien pour une date donnée
     */
    public List<TechnicianInterventionDTO> getInterventionsByTechnicianAndDate(Long technicienId, LocalDateTime date) {
        return interventionRepository.findAll().stream()
                .filter(i -> i.getTechnicien() != null && i.getTechnicien().getId().equals(technicienId))
                .filter(i -> i.getDatePrevue() != null && i.getDatePrevue().toLocalDate().equals(date.toLocalDate()))
                .map(this::convertToTechnicianDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupère l'historique des interventions terminées d'un technicien
     */
    public List<TechnicianInterventionDTO> getCompletedInterventionsByTechnician(Long technicienId) {
        return interventionRepository.findAll().stream()
                .filter(i -> i.getTechnicien() != null && i.getTechnicien().getId().equals(technicienId))
                .filter(i -> "Terminée".equals(i.getStatut()))
                .map(this::convertToTechnicianDTO)
                .collect(Collectors.toList());
    }

    /**
     * Met à jour le statut d'une intervention
     */
    public Optional<Intervention> updateInterventionStatus(Long interventionId, UpdateInterventionStatusDTO dto) {
        return interventionRepository.findById(interventionId).map(intervention -> {
            intervention.setStatut(dto.getStatut());
            
            // Si un rapport est fourni, l'ajouter
            if (dto.getRapport() != null && !dto.getRapport().trim().isEmpty()) {
                intervention.setRapport(dto.getRapport());
            }
            
            // Mettre à jour les dates selon le statut
            if ("En cours".equals(dto.getStatut()) && intervention.getDateDebut() == null) {
                intervention.setDateDebut(LocalDateTime.now());
            } else if ("Terminée".equals(dto.getStatut())) {
                intervention.setDateFin(LocalDateTime.now());
            }
            
            return interventionRepository.save(intervention);
        });
    }

    /**
     * Ajoute un rapport à une intervention
     */
    public Optional<Intervention> addReportToIntervention(Long interventionId, String rapport) {
        return interventionRepository.findById(interventionId).map(intervention -> {
            intervention.setRapport(rapport);
            return interventionRepository.save(intervention);
        });
    }

    /**
     * Récupère les statistiques d'un technicien
     */
    public TechnicianStatisticsDTO getTechnicianStatistics(Long technicienId) {
        List<Intervention> technicianInterventions = interventionRepository.findAll().stream()
                .filter(i -> i.getTechnicien() != null && i.getTechnicien().getId().equals(technicienId))
                .collect(Collectors.toList());

        long total = technicianInterventions.size();
        long enAttente = technicianInterventions.stream().filter(i -> "En attente".equals(i.getStatut())).count();
        long enCours = technicianInterventions.stream().filter(i -> "En cours".equals(i.getStatut())).count();
        long terminees = technicianInterventions.stream().filter(i -> "Terminée".equals(i.getStatut())).count();
        long urgentes = technicianInterventions.stream().filter(i -> "Haute".equals(i.getUrgence())).count();

        return new TechnicianStatisticsDTO(total, enAttente, enCours, terminees, urgentes);
    }

    /**
     * Convertit une Intervention en TechnicianInterventionDTO
     */
    private TechnicianInterventionDTO convertToTechnicianDTO(Intervention intervention) {
        return new TechnicianInterventionDTO(
                intervention.getId(),
                intervention.getMachine() != null ? intervention.getMachine().getName() : null,
                intervention.getDescription(),
                intervention.getLieu(),
                intervention.getUrgence(),
                intervention.getStatut(),
                intervention.getDatePrevue(),
                intervention.getEstimatedDuration(),
                intervention.getRapport(),
                intervention.getDateDebut(),
                intervention.getDateFin(),
                intervention.getMachine() != null ? intervention.getMachine().getId() : null,
                intervention.getTechnicien() != null ? intervention.getTechnicien().getId() : null
        );
    }

    // Classe interne pour les statistiques du technicien
    public static class TechnicianStatisticsDTO {
        private long total;
        private long enAttente;
        private long enCours;
        private long terminees;
        private long urgentes;

        public TechnicianStatisticsDTO(long total, long enAttente, long enCours, long terminees, long urgentes) {
            this.total = total;
            this.enAttente = enAttente;
            this.enCours = enCours;
            this.terminees = terminees;
            this.urgentes = urgentes;
        }

        // Getters
        public long getTotal() { return total; }
        public long getEnAttente() { return enAttente; }
        public long getEnCours() { return enCours; }
        public long getTerminees() { return terminees; }
        public long getUrgentes() { return urgentes; }
    }
} 