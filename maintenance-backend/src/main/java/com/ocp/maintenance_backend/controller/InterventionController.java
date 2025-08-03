package com.ocp.maintenance_backend.controller;

import com.ocp.maintenance_backend.dto.InterventionRequestDTO;
import com.ocp.maintenance_backend.entity.Intervention;
import com.ocp.maintenance_backend.entity.Machine;
import com.ocp.maintenance_backend.entity.User;
import com.ocp.maintenance_backend.repository.MachineRepository;
import com.ocp.maintenance_backend.repository.UserRepository;
import com.ocp.maintenance_backend.service.InterventionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/interventions")
@CrossOrigin(origins = "*")
public class InterventionController {

    @Autowired
    private InterventionService interventionService;
    @Autowired
    private MachineRepository machineRepository;
    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public Intervention createIntervention(@RequestBody InterventionRequestDTO dto) {
        Machine machine = machineRepository.findById(dto.getMachineId()).orElseThrow();
        User technicien = null;
        if (dto.getTechnicienId() != null) {
            technicien = userRepository.findById(dto.getTechnicienId()).orElse(null);
        }
        Intervention intervention = new Intervention();
        intervention.setMachine(machine);
        intervention.setTechnicien(technicien);
        intervention.setDescription(dto.getDescription());
        intervention.setUrgence(dto.getUrgence());
        intervention.setStatut(dto.getStatut());
        return interventionService.create(intervention);
    }

    @GetMapping
    public List<Intervention> getInterventions() {
        return interventionService.findAll();
    }

    @GetMapping("/count")
    public long countInterventions(@RequestParam(required = false) String statut) {
        if (statut != null) return interventionService.countByStatut(statut);
        return interventionService.countAll();
    }
    @GetMapping("/count/unassigned")
    public long countUnassigned() {
        return interventionService.countUnassigned();
    }
    @GetMapping("/count/by-technician/{id}")
    public long countByTechnician(@PathVariable Long id) {
        return interventionService.countByTechnician(id);
    }
    @GetMapping("/count/by-machine/{id}")
    public long countByMachine(@PathVariable Long id) {
        return interventionService.countByMachine(id);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Intervention> getIntervention(@PathVariable Long id) {
        return interventionService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Intervention> updateIntervention(@PathVariable Long id, @RequestBody InterventionRequestDTO dto) {
        Machine machine = machineRepository.findById(dto.getMachineId()).orElseThrow();
        User technicien = null;
        if (dto.getTechnicienId() != null) {
            technicien = userRepository.findById(dto.getTechnicienId()).orElse(null);
        }
        return interventionService.update(id, machine, technicien, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIntervention(@PathVariable Long id) {
        if (interventionService.delete(id)) return ResponseEntity.noContent().build();
        return ResponseEntity.notFound().build();
    }
} 