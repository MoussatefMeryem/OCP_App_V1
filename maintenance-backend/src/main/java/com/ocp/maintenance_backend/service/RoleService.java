package com.ocp.maintenance_backend.service;

import com.ocp.maintenance_backend.entity.Role;
import com.ocp.maintenance_backend.entity.Permission;
import com.ocp.maintenance_backend.repository.RoleRepository;
import com.ocp.maintenance_backend.repository.PermissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RoleService {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    public List<Role> findAll() {
        return roleRepository.findAll();
    }

    public Optional<Role> findById(Long id) {
        return roleRepository.findById(id);
    }

    public Role create(Role role) {
        return roleRepository.save(role);
    }

    public Optional<Role> update(Long id, Role role) {
        return roleRepository.findById(id).map(existing -> {
            existing.setName(role.getName());
            existing.setPermissions(role.getPermissions());
            return roleRepository.save(existing);
        });
    }

    public boolean delete(Long id) {
        if (roleRepository.existsById(id)) {
            roleRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // Méthode pour créer un rôle avec des permissions
    public Role createWithPermissions(String name, List<Long> permissionIds) {
        Role role = new Role();
        role.setName(name);
        if (permissionIds != null && !permissionIds.isEmpty()) {
            Set<Permission> permissions = permissionIds.stream()
                .map(id -> permissionRepository.findById(id))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet());
            role.setPermissions(permissions);
        }
        return roleRepository.save(role);
    }

    // Méthode pour mettre à jour un rôle avec des permissions
    public Optional<Role> updateWithPermissions(Long id, String name, List<Long> permissionIds) {
        return roleRepository.findById(id).map(existing -> {
            existing.setName(name);
            if (permissionIds != null) {
                Set<Permission> permissions = permissionIds.stream()
                    .map(permId -> permissionRepository.findById(permId))
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toSet());
                existing.setPermissions(permissions);
            } else {
                existing.setPermissions(null);
            }
            return roleRepository.save(existing);
        });
    }
} 