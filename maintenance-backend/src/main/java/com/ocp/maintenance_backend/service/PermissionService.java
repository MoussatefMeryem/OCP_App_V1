package com.ocp.maintenance_backend.service;

import com.ocp.maintenance_backend.entity.Permission;
import com.ocp.maintenance_backend.repository.PermissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PermissionService {

    @Autowired
    private PermissionRepository permissionRepository;

    public List<Permission> findAll() {
        return permissionRepository.findAll();
    }

    public Optional<Permission> findById(Long id) {
        return permissionRepository.findById(id);
    }

    public Permission create(Permission permission) {
        return permissionRepository.save(permission);
    }

    public Optional<Permission> update(Long id, Permission permission) {
        return permissionRepository.findById(id).map(existing -> {
            existing.setName(permission.getName());
            return permissionRepository.save(existing);
        });
    }

    public boolean delete(Long id) {
        if (permissionRepository.existsById(id)) {
            permissionRepository.deleteById(id);
            return true;
        }
        return false;
    }
} 