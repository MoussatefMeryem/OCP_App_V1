package com.ocp.maintenance_backend.service;

import com.ocp.maintenance_backend.entity.Machine;
import com.ocp.maintenance_backend.repository.MachineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MachineService {

    @Autowired
    private MachineRepository machineRepository;

    public Machine create(Machine machine) {
        return machineRepository.save(machine);
    }

    public List<Machine> findAll() {
        return machineRepository.findAll();
    }

    public Machine update(Long id, Machine machineUpdate) {
        return machineRepository.findById(id).map(machine -> {
            machine.setName(machineUpdate.getName());
            machine.setDescription(machineUpdate.getDescription());
            machine.setLocation(machineUpdate.getLocation());
            machine.setStatus(machineUpdate.getStatus());
            return machineRepository.save(machine);
        }).orElse(null);
    }

    public boolean delete(Long id) {
        if (machineRepository.existsById(id)) {
            machineRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public long countMachines() {
        return machineRepository.count();
    }
} 