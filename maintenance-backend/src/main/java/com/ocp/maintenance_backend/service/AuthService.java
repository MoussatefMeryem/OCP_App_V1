package com.ocp.maintenance_backend.service;

import com.ocp.maintenance_backend.config.JwtUtils;
import com.ocp.maintenance_backend.dto.LoginRequestDTO;
import com.ocp.maintenance_backend.dto.LoginResponseDTO;
import com.ocp.maintenance_backend.dto.RegisterRequestDTO;
import com.ocp.maintenance_backend.entity.Role;
import com.ocp.maintenance_backend.entity.User;
import com.ocp.maintenance_backend.repository.RoleRepository;
import com.ocp.maintenance_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public LoginResponseDTO login(LoginRequestDTO request) {
        System.out.println("Tentative de connexion pour l'email: " + request.getEmail());
        
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    System.out.println("Utilisateur non trouvé pour l'email: " + request.getEmail());
                    return new RuntimeException("Email ou mot de passe incorrect");
                });

        System.out.println("Utilisateur trouvé: " + user.getUsername() + " avec " + user.getRoles().size() + " rôle(s)");

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            System.out.println("Mot de passe incorrect pour l'utilisateur: " + user.getEmail());
            throw new RuntimeException("Email ou mot de passe incorrect");
        }

        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            System.out.println("Aucun rôle trouvé pour l'utilisateur: " + user.getEmail());
            throw new RuntimeException("Utilisateur sans rôle");
        }

        String roleName = user.getRoles().iterator().next().getName();
        String token = jwtUtils.generateJwtToken(user.getEmail(), roleName);
        
        System.out.println("Connexion réussie pour: " + user.getEmail() + " avec le rôle: " + roleName);

        return new LoginResponseDTO(token, user.getUsername(), roleName);
    }

    public LoginResponseDTO register(RegisterRequestDTO request) {
        System.out.println("=== DÉBUT INSCRIPTION ===");
        System.out.println("Email: " + request.getEmail());
        System.out.println("Username: " + request.getUsername());
        System.out.println("Rôles demandés: " + request.getRoles());

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email déjà utilisé.");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        Set<Role> roles = new HashSet<>();

        if (request.getRoles() != null && !request.getRoles().isEmpty()) {
            System.out.println("Traitement des rôles spécifiés...");
            for (String roleStr : request.getRoles()) {
                System.out.println("Traitement du rôle: '" + roleStr + "'");
                
                if (roleStr == null || roleStr.trim().isEmpty()) {
                    System.out.println("Rôle vide ou null ignoré: '" + roleStr + "'");
                    continue;
                }
                
                String roleName = roleStr.toUpperCase().trim();
                System.out.println("Recherche du rôle: '" + roleName + "'");
                
                Role role = roleRepository.findByName(roleName)
                        .orElseThrow(() -> new RuntimeException("Rôle invalide : " + roleName));
                
                System.out.println("Rôle trouvé: " + role.getName() + " (ID: " + role.getId() + ")");
                roles.add(role);
            }
        } else {
            System.out.println("Aucun rôle spécifié, utilisation du rôle par défaut TECHNICIAN");
            Role defaultRole = roleRepository.findByName("TECHNICIAN")
                    .orElseThrow(() -> new RuntimeException("Rôle par défaut TECHNICIAN non trouvé"));
            roles.add(defaultRole);
            System.out.println("Rôle par défaut ajouté: " + defaultRole.getName() + " (ID: " + defaultRole.getId() + ")");
        }

        System.out.println("Nombre de rôles avant association: " + roles.size());
        user.setRoles(roles);
        System.out.println("Rôles associés à l'utilisateur: " + user.getRoles().size());

        User savedUser = userRepository.save(user);
        System.out.println("Utilisateur créé avec succès: " + savedUser.getEmail() + " (ID: " + savedUser.getId() + ")");
        System.out.println("Rôles après sauvegarde: " + savedUser.getRoles().size());
        
        // Vérification supplémentaire après sauvegarde
        if (savedUser.getRoles() == null || savedUser.getRoles().isEmpty()) {
            System.out.println("⚠️ ATTENTION: L'utilisateur sauvegardé n'a aucun rôle!");
        } else {
            System.out.println("✅ Rôles confirmés après sauvegarde:");
            for (Role role : savedUser.getRoles()) {
                System.out.println("  - " + role.getName() + " (ID: " + role.getId() + ")");
            }
        }

        LoginRequestDTO login = new LoginRequestDTO();
        login.setEmail(request.getEmail());
        login.setPassword(request.getPassword());

        System.out.println("=== FIN INSCRIPTION ===");
        return this.login(login);
    }

}
