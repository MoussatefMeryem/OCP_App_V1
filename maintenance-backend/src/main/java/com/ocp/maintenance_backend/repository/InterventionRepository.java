package com.ocp.maintenance_backend.repository;

import com.ocp.maintenance_backend.entity.Intervention;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InterventionRepository extends JpaRepository<Intervention, Long> {
    // Méthodes personnalisées si besoin
} 