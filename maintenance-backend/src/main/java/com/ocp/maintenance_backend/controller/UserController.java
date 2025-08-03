package com.ocp.maintenance_backend.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import com.ocp.maintenance_backend.service.UserService;
import com.ocp.maintenance_backend.dto.UserDTO;
import com.ocp.maintenance_backend.dto.CreateUserRequestDTO;
import com.ocp.maintenance_backend.entity.User;
import com.ocp.maintenance_backend.entity.Role;
import com.ocp.maintenance_backend.repository.RoleRepository;
import org.springframework.http.ResponseEntity;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {
    @Autowired
    private UserService userService;
    
    @Autowired
    private RoleRepository roleRepository;
    
    // Lister ou rechercher les utilisateurs
    @GetMapping
    public List<UserDTO> getUsers(@RequestParam(required = false) String username,
                                  @RequestParam(required = false) String email,
                                  @RequestParam(required = false) Role role) {
        if (username != null || email != null || role != null) {
            return userService.search(username, email, role);
        }
        return userService.findAll();
    }

    // Ajouter un utilisateur
    @PostMapping
    public UserDTO createUser(@RequestBody CreateUserRequestDTO request) {
        System.out.println("=== UserController.createUser() ===");
        System.out.println("Request reçue: " + request.toString());
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        
        // Assigner le rôle spécifié ou le rôle par défaut
        Set<Role> roles = new HashSet<>();
        String roleName = request.getRole();
        if (roleName == null || roleName.trim().isEmpty()) {
            roleName = "TECHNICIAN"; // Rôle par défaut
        }
        
        // Rendre la variable final pour la lambda expression
        final String finalRoleName = roleName;
        
        System.out.println("Recherche du rôle: '" + finalRoleName + "'");
        Role role = roleRepository.findByName(finalRoleName.toUpperCase())
                .orElseThrow(() -> new RuntimeException("Rôle invalide : " + finalRoleName));
        
        roles.add(role);
        user.setRoles(roles);
        
        System.out.println("Rôle assigné: " + role.getName() + " (ID: " + role.getId() + ")");
        
        return userService.create(user);
    }

    // Modifier un utilisateur
    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> updateUser(@PathVariable Long id, @RequestBody User user) {
        UserDTO updated = userService.update(id, user);
        if (updated == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(updated);
    }

    // Supprimer un utilisateur
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        if (userService.delete(id)) return ResponseEntity.noContent().build();
        return ResponseEntity.notFound().build();
    }

    // Changer le rôle d'un utilisateur
    @PatchMapping("/{id}/role")
    public ResponseEntity<UserDTO> changeUserRole(@PathVariable Long id, @RequestParam String role) {
        UserDTO updated = userService.changeRole(id, role);
        if (updated == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/count/technicians")
    public long countTechnicians() {
        return userService.countTechnicians();
    }
} 