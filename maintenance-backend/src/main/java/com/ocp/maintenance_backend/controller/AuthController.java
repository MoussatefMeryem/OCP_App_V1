package com.ocp.maintenance_backend.controller;

import com.ocp.maintenance_backend.dto.LoginRequestDTO;
import com.ocp.maintenance_backend.dto.LoginResponseDTO;
import com.ocp.maintenance_backend.dto.RegisterRequestDTO;
import com.ocp.maintenance_backend.entity.Role;
import com.ocp.maintenance_backend.entity.User;
import com.ocp.maintenance_backend.repository.RoleRepository;
import com.ocp.maintenance_backend.repository.UserRepository;
import com.ocp.maintenance_backend.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.stream.Collectors;
import org.springframework.security.crypto.password.PasswordEncoder;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/test")
    public ResponseEntity<Map<String, String>> test() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Auth API is working!");
        response.put("status", "OK");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/test-users")
    public ResponseEntity<?> testUsers() {
        try {
            List<User> users = userRepository.findAll();
            Map<String, Object> response = new HashMap<>();
            response.put("totalUsers", users.size());
            
            List<Map<String, Object>> usersList = new ArrayList<>();
            for (User user : users) {
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("id", user.getId());
                userMap.put("username", user.getUsername());
                userMap.put("email", user.getEmail());
                userMap.put("rolesCount", user.getRoles() != null ? user.getRoles().size() : 0);
                
                List<Map<String, Object>> rolesList = new ArrayList<>();
                if (user.getRoles() != null) {
                    for (Role role : user.getRoles()) {
                        Map<String, Object> roleMap = new HashMap<>();
                        roleMap.put("id", role.getId());
                        roleMap.put("name", role.getName());
                        rolesList.add(roleMap);
                    }
                }
                userMap.put("roles", rolesList);
                usersList.add(userMap);
            }
            response.put("users", usersList);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/roles")
    public ResponseEntity<?> getRoles() {
        try {
            List<Role> roles = roleRepository.findAll();
            Map<String, Object> response = new HashMap<>();
            response.put("roles", roles.stream().map(role -> {
                Map<String, Object> roleMap = new HashMap<>();
                roleMap.put("id", role.getId());
                roleMap.put("name", role.getName());
                return roleMap;
            }).collect(Collectors.toList()));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO request) {
        try {
            LoginResponseDTO response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequestDTO request) {
        try {
            System.out.println("=== REGISTER CONTROLLER ===");
            System.out.println("Request reçue: " + request.toString());
            System.out.println("Roles dans la request: " + request.getRoles());
            System.out.println("Roles null? " + (request.getRoles() == null));
            
            LoginResponseDTO response = authService.register(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("Erreur dans register: " + e.getMessage());
            e.printStackTrace();
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/debug-register")
    public ResponseEntity<?> debugRegister(@RequestBody RegisterRequestDTO request) {
        try {
            System.out.println("=== DEBUG REGISTER ===");
            System.out.println("Request reçue: " + request.toString());
            System.out.println("Roles dans la request: " + request.getRoles());
            
            // Vérifier les rôles existants
            List<Role> allRoles = roleRepository.findAll();
            System.out.println("Rôles disponibles en base:");
            for (Role role : allRoles) {
                System.out.println("  - " + role.getName() + " (ID: " + role.getId() + ")");
            }
            
            // Tester la recherche de rôles
            if (request.getRoles() != null) {
                for (String roleStr : request.getRoles()) {
                    System.out.println("Test recherche du rôle: '" + roleStr + "'");
                    try {
                        Role foundRole = roleRepository.findByName(roleStr.toUpperCase()).orElse(null);
                        if (foundRole != null) {
                            System.out.println("  ✅ Rôle trouvé: " + foundRole.getName() + " (ID: " + foundRole.getId() + ")");
                        } else {
                            System.out.println("  ❌ Rôle NON trouvé: " + roleStr);
                        }
                    } catch (Exception e) {
                        System.out.println("  ❌ Erreur lors de la recherche: " + e.getMessage());
                    }
                }
            }
            
            // Créer l'utilisateur sans le sauvegarder pour voir
            User user = new User();
            user.setUsername(request.getUsername());
            user.setEmail(request.getEmail());
            user.setPassword("password"); // Temporaire pour le debug
            
            Set<Role> roles = new HashSet<>();
            if (request.getRoles() != null && !request.getRoles().isEmpty()) {
                for (String roleStr : request.getRoles()) {
                    if (roleStr != null && !roleStr.trim().isEmpty()) {
                        Role role = roleRepository.findByName(roleStr.toUpperCase())
                                .orElse(null);
                        if (role != null) {
                            roles.add(role);
                            System.out.println("Rôle ajouté à l'utilisateur: " + role.getName());
                        }
                    }
                }
            }
            
            user.setRoles(roles);
            System.out.println("Rôles associés à l'utilisateur: " + user.getRoles().size());
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Debug terminé");
            response.put("rolesFound", roles.size());
            response.put("userRoles", user.getRoles().stream().map(Role::getName).collect(Collectors.toList()));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("Erreur dans debug-register: " + e.getMessage());
            e.printStackTrace();
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/test-create-user")
    public ResponseEntity<?> testCreateUser() {
        try {
            System.out.println("=== TEST CREATE USER ===");
            
            // Vérifier les rôles existants
            List<Role> allRoles = roleRepository.findAll();
            System.out.println("Rôles disponibles: " + allRoles.size());
            for (Role role : allRoles) {
                System.out.println("  - " + role.getName() + " (ID: " + role.getId() + ")");
            }
            
            // Créer un utilisateur de test
            User testUser = new User();
            testUser.setUsername("testuser");
            testUser.setEmail("test@example.com");
            testUser.setPassword(passwordEncoder.encode("password"));
            
            // Assigner le rôle TECHNICIAN
            Role technicianRole = roleRepository.findByName("TECHNICIAN")
                    .orElseThrow(() -> new RuntimeException("Rôle TECHNICIAN non trouvé"));
            
            Set<Role> roles = new HashSet<>();
            roles.add(technicianRole);
            testUser.setRoles(roles);
            
            System.out.println("Utilisateur créé avec " + testUser.getRoles().size() + " rôle(s)");
            
            // Sauvegarder l'utilisateur
            User savedUser = userRepository.save(testUser);
            
            System.out.println("Utilisateur sauvegardé avec ID: " + savedUser.getId());
            System.out.println("Rôles après sauvegarde: " + savedUser.getRoles().size());
            
            // Vérifier les rôles après sauvegarde
            for (Role role : savedUser.getRoles()) {
                System.out.println("  - " + role.getName() + " (ID: " + role.getId() + ")");
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Utilisateur de test créé avec succès");
            response.put("userId", savedUser.getId());
            response.put("userEmail", savedUser.getEmail());
            response.put("rolesCount", savedUser.getRoles().size());
            response.put("roles", savedUser.getRoles().stream().map(Role::getName).collect(Collectors.toList()));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("Erreur dans test-create-user: " + e.getMessage());
            e.printStackTrace();
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/debug-database")
    public ResponseEntity<?> debugDatabase() {
        try {
            System.out.println("=== DEBUG DATABASE ===");
            
            // Vérifier les rôles
            List<Role> allRoles = roleRepository.findAll();
            System.out.println("Rôles en base (" + allRoles.size() + "):");
            for (Role role : allRoles) {
                System.out.println("  - " + role.getName() + " (ID: " + role.getId() + ")");
            }
            
            // Vérifier les utilisateurs
            List<User> allUsers = userRepository.findAll();
            System.out.println("Utilisateurs en base (" + allUsers.size() + "):");
            for (User user : allUsers) {
                System.out.println("  - " + user.getEmail() + " (ID: " + user.getId() + ")");
                System.out.println("    Rôles: " + (user.getRoles() != null ? user.getRoles().size() : 0));
                if (user.getRoles() != null) {
                    for (Role role : user.getRoles()) {
                        System.out.println("      * " + role.getName() + " (ID: " + role.getId() + ")");
                    }
                }
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("rolesCount", allRoles.size());
            response.put("usersCount", allUsers.size());
            
            List<Map<String, Object>> rolesList = new ArrayList<>();
            for (Role role : allRoles) {
                Map<String, Object> roleMap = new HashMap<>();
                roleMap.put("id", role.getId());
                roleMap.put("name", role.getName());
                rolesList.add(roleMap);
            }
            response.put("roles", rolesList);
            
            List<Map<String, Object>> usersList = new ArrayList<>();
            for (User user : allUsers) {
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("id", user.getId());
                userMap.put("email", user.getEmail());
                userMap.put("username", user.getUsername());
                userMap.put("rolesCount", user.getRoles() != null ? user.getRoles().size() : 0);
                
                List<Map<String, Object>> userRolesList = new ArrayList<>();
                if (user.getRoles() != null) {
                    for (Role role : user.getRoles()) {
                        Map<String, Object> userRoleMap = new HashMap<>();
                        userRoleMap.put("id", role.getId());
                        userRoleMap.put("name", role.getName());
                        userRolesList.add(userRoleMap);
                    }
                }
                userMap.put("roles", userRolesList);
                usersList.add(userMap);
            }
            response.put("users", usersList);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("Erreur dans debug-database: " + e.getMessage());
            e.printStackTrace();
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
