package com.ocp.maintenance_backend.repository;

import com.ocp.maintenance_backend.entity.Machine;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MachineRepository extends JpaRepository<Machine, Long> {
    // Rechercher une machine par son nom
    Optional<Machine> findByName(String name);
} 