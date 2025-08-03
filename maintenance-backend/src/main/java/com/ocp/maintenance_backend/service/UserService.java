package com.ocp.maintenance_backend.service;

import com.ocp.maintenance_backend.entity.User;
import com.ocp.maintenance_backend.repository.UserRepository;
import com.ocp.maintenance_backend.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import com.ocp.maintenance_backend.dto.UserDTO;
import com.ocp.maintenance_backend.entity.Role;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.HashSet;
import java.util.Set;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder; // Ajouté

    // Trouver un utilisateur par email
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // Sauvegarder un utilisateur
    public User save(User user) {
        return userRepository.save(user);
    }

    // Lister tous les utilisateurs
    public List<UserDTO> findAll() {
        return userRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // Rechercher par nom, email ou rôle
    public List<UserDTO> search(String username, String email, Role role) {
        return userRepository.findAll().stream()
                .filter(u -> (username == null || u.getUsername().toLowerCase().contains(username.toLowerCase()))
                        && (email == null || u.getEmail().toLowerCase().contains(email.toLowerCase()))
                        && (role == null || u.getRoles().contains(role)))
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // Trouver par id
    public UserDTO findById(Long id) {
        return userRepository.findById(id).map(this::toDTO).orElse(null);
    }

    // Ajouter un utilisateur
    public UserDTO create(User user) {
        System.out.println("=== UserService.create() ===");
        System.out.println("User reçu: " + user.getUsername() + " - " + user.getEmail());
        System.out.println("Rôles reçus: " + (user.getRoles() != null ? user.getRoles().size() : "null"));
        
        // Hash le mot de passe
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        // Si aucun rôle n'est assigné, assigner le rôle par défaut TECHNICIAN
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            System.out.println("⚠️ Aucun rôle assigné, attribution du rôle par défaut: TECHNICIAN");
            Role defaultRole = roleRepository.findByName("TECHNICIAN")
                    .orElseThrow(() -> new RuntimeException("Rôle par défaut TECHNICIAN non trouvé"));
            Set<Role> roles = new HashSet<>();
            roles.add(defaultRole);
            user.setRoles(roles);
            System.out.println("✅ Rôle par défaut assigné: " + defaultRole.getName() + " (ID: " + defaultRole.getId() + ")");
        } else {
            System.out.println("✅ Rôles déjà assignés: " + user.getRoles().size() + " rôle(s)");
            for (Role role : user.getRoles()) {
                System.out.println("  - " + role.getName() + " (ID: " + role.getId() + ")");
            }
        }
        
        // Vérifier que les rôles existent en base
        Set<Role> validatedRoles = new HashSet<>();
        for (Role role : user.getRoles()) {
            Role existingRole = roleRepository.findById(role.getId())
                    .orElseThrow(() -> new RuntimeException("Rôle non trouvé en base: " + role.getName()));
            validatedRoles.add(existingRole);
            System.out.println("✅ Rôle validé: " + existingRole.getName() + " (ID: " + existingRole.getId() + ")");
        }
        user.setRoles(validatedRoles);
        
        User savedUser = userRepository.save(user);
        System.out.println("✅ Utilisateur créé avec succès: " + savedUser.getEmail());
        System.out.println("   - ID: " + savedUser.getId());
        System.out.println("   - Rôles après sauvegarde: " + savedUser.getRoles().size() + " rôle(s)");
        for (Role role : savedUser.getRoles()) {
            System.out.println("     * " + role.getName() + " (ID: " + role.getId() + ")");
        }
        
        return toDTO(savedUser);
    }

    // Modifier un utilisateur
    public UserDTO update(Long id, User userUpdate) {
        return userRepository.findById(id).map(user -> {
            user.setUsername(userUpdate.getUsername());
            user.setEmail(userUpdate.getEmail());
            if (userUpdate.getPassword() != null) user.setPassword(userUpdate.getPassword());
            user.setRoles(userUpdate.getRoles());
            return toDTO(userRepository.save(user));
        }).orElse(null);
    }

    // Supprimer un utilisateur
    public boolean delete(Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // Changer le rôle d'un utilisateur
    public UserDTO changeRole(Long id, String newRoleName) {
        return userRepository.findById(id).map(user -> {
            Role newRole = roleRepository.findByName(newRoleName)
                    .orElseThrow(() -> new RuntimeException("Rôle non trouvé: " + newRoleName));
            Set<Role> roles = new HashSet<>();
            roles.add(newRole);
            user.setRoles(roles);
            return toDTO(userRepository.save(user));
        }).orElse(null);
    }

    public long countTechnicians() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRoles().stream().anyMatch(role -> "TECHNICIAN".equals(role.getName())))
                .count();
    }

    // Conversion User -> UserDTO
    private UserDTO toDTO(User user) {
        // Prendre le premier rôle pour la compatibilité avec UserDTO
        String primaryRoleName = user.getRoles().isEmpty() ? null : user.getRoles().iterator().next().getName();
        return new UserDTO(user.getId(), user.getUsername(), user.getEmail(), primaryRoleName);
    }
}
