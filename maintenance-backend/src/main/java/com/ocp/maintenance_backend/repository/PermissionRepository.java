package com.ocp.maintenance_backend.repository;

import com.ocp.maintenance_backend.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
    // Méthodes personnalisées si besoin
} 