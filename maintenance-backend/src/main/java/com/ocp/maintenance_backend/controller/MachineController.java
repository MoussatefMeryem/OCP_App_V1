package com.ocp.maintenance_backend.controller;

import com.ocp.maintenance_backend.entity.Machine;
import com.ocp.maintenance_backend.service.MachineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.List;

@RestController
@RequestMapping("/api/machines")
@CrossOrigin(origins = "*")
public class MachineController {

    @Autowired
    private MachineService machineService;

    @PostMapping
    public Machine createMachine(@RequestBody Machine machine) {
        return machineService.create(machine);
    }

    @GetMapping
    public List<Machine> getMachines() {
        return machineService.findAll();
    }

    @GetMapping("/count")
    public long countMachines() {
        return machineService.countMachines();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Machine> updateMachine(@PathVariable Long id, @RequestBody Machine machine) {
        Machine updated = machineService.update(id, machine);
        if (updated == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMachine(@PathVariable Long id) {
        boolean deleted = machineService.delete(id);
        if (deleted) return ResponseEntity.noContent().build();
        return ResponseEntity.notFound().build();
    }
} 