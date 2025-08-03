package com.ocp.maintenance_backend;

import com.ocp.maintenance_backend.entity.Role;
import com.ocp.maintenance_backend.entity.User;
import com.ocp.maintenance_backend.repository.RoleRepository;
import com.ocp.maintenance_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import com.ocp.maintenance_backend.entity.Machine;
import com.ocp.maintenance_backend.repository.MachineRepository;
import com.ocp.maintenance_backend.entity.Intervention;
import com.ocp.maintenance_backend.repository.InterventionRepository;

@SpringBootApplication
public class MaintenanceBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(MaintenanceBackendApplication.class, args);
	}

	@Bean
	public CommandLineRunner initData(UserRepository userRepository, RoleRepository roleRepository, 
                                   PasswordEncoder passwordEncoder, MachineRepository machineRepository,
                                   InterventionRepository interventionRepository) {
        return args -> {
            System.out.println("=== Initialisation des données ===");
            
            // Créer les rôles s'ils n'existent pas
            Role adminRole = roleRepository.findByName("ADMIN").orElseGet(() -> {
                Role role = new Role("ADMIN");
                return roleRepository.save(role);
            });
            
            Role technicianRole = roleRepository.findByName("TECHNICIAN").orElseGet(() -> {
                Role role = new Role("TECHNICIAN");
                return roleRepository.save(role);
            });
            
            Role managerRole = roleRepository.findByName("MANAGER").orElseGet(() -> {
                Role role = new Role("MANAGER");
                return roleRepository.save(role);
            });
            
            System.out.println("✅ Rôles créés/vérifiés");
            
            // Créer l'utilisateur admin s'il n'existe pas
            if (!userRepository.findByEmail("admin@example.com").isPresent()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setEmail("admin@example.com");
                admin.setPassword(passwordEncoder.encode("password"));
                
                // Créer un nouveau Set pour éviter les problèmes de détachement
                Set<Role> adminRoles = new HashSet<>();
                adminRoles.add(adminRole);
                admin.setRoles(adminRoles);
                
                userRepository.save(admin);
                System.out.println("✅ Utilisateur admin créé");
            } else {
                System.out.println("ℹ️ Utilisateur admin existe déjà");
            }
            
            // Créer l'utilisateur technicien s'il n'existe pas
            User technician = userRepository.findByEmail("technician@example.com").orElseGet(() -> {
                User user = new User();
                user.setUsername("technician");
                user.setEmail("technician@example.com");
                user.setPassword(passwordEncoder.encode("password"));
                
                // Créer un nouveau Set pour éviter les problèmes de détachement
                Set<Role> technicianRoles = new HashSet<>();
                technicianRoles.add(technicianRole);
                user.setRoles(technicianRoles);
                
                return userRepository.save(user);
            });
            
            if (technician.getId() == null) {
                System.out.println("✅ Utilisateur technicien créé");
            } else {
                System.out.println("ℹ️ Utilisateur technicien existe déjà");
            }
            
            // Créer des machines de test
            Machine machine1 = machineRepository.findByName("Pompe A1").orElseGet(() -> {
                Machine machine = new Machine();
                machine.setName("Pompe A1");
                machine.setDescription("Pompe principale du système A");
                machine.setLocation("Atelier 3");
                machine.setStatus(Machine.Status.EN_SERVICE);
                return machineRepository.save(machine);
            });
            
            Machine machine2 = machineRepository.findByName("Convoyeur B2").orElseGet(() -> {
                Machine machine = new Machine();
                machine.setName("Convoyeur B2");
                machine.setDescription("Convoyeur de tri automatique");
                machine.setLocation("Zone de tri");
                machine.setStatus(Machine.Status.EN_SERVICE);
                return machineRepository.save(machine);
            });
            
            Machine machine3 = machineRepository.findByName("Broyeur C3").orElseGet(() -> {
                Machine machine = new Machine();
                machine.setName("Broyeur C3");
                machine.setDescription("Broyeur industriel pour matériaux");
                machine.setLocation("Atelier 1");
                machine.setStatus(Machine.Status.EN_SERVICE);
                return machineRepository.save(machine);
            });
            
            System.out.println("✅ Machines de test créées/vérifiées");
            
            // Créer des interventions de test pour le technicien
            if (interventionRepository.count() == 0) {
                // Intervention 1 - En attente
                Intervention intervention1 = new Intervention();
                intervention1.setMachine(machine1);
                intervention1.setTechnicien(technician);
                intervention1.setDescription("Fuite d'huile détectée");
                intervention1.setLieu("Atelier 3");
                intervention1.setUrgence("Haute");
                intervention1.setStatut("En attente");
                intervention1.setDatePrevue(LocalDateTime.now().plusDays(1).withHour(9).withMinute(0));
                intervention1.setEstimatedDuration("2h");
                interventionRepository.save(intervention1);
                
                // Intervention 2 - En cours
                Intervention intervention2 = new Intervention();
                intervention2.setMachine(machine2);
                intervention2.setTechnicien(technician);
                intervention2.setDescription("Bruit anormal au niveau du moteur principal");
                intervention2.setLieu("Zone de tri");
                intervention2.setUrgence("Moyenne");
                intervention2.setStatut("En cours");
                intervention2.setDatePrevue(LocalDateTime.now().plusDays(2).withHour(14).withMinute(0));
                intervention2.setEstimatedDuration("1h30");
                intervention2.setDateDebut(LocalDateTime.now().minusHours(2));
                intervention2.setRapport("Inspection en cours...");
                interventionRepository.save(intervention2);
                
                // Intervention 3 - Terminée
                Intervention intervention3 = new Intervention();
                intervention3.setMachine(machine3);
                intervention3.setTechnicien(technician);
                intervention3.setDescription("Maintenance préventive trimestrielle");
                intervention3.setLieu("Atelier 1");
                intervention3.setUrgence("Basse");
                intervention3.setStatut("Terminée");
                intervention3.setDatePrevue(LocalDateTime.now().minusDays(1).withHour(8).withMinute(0));
                intervention3.setEstimatedDuration("3h");
                intervention3.setDateDebut(LocalDateTime.now().minusDays(1).withHour(8).withMinute(0));
                intervention3.setDateFin(LocalDateTime.now().minusDays(1).withHour(11).withMinute(0));
                intervention3.setRapport("Maintenance préventive effectuée avec succès. Toutes les pièces vérifiées et lubrifiées.");
                interventionRepository.save(intervention3);
                
                // Intervention 4 - Urgente
                Intervention intervention4 = new Intervention();
                intervention4.setMachine(machine1);
                intervention4.setTechnicien(technician);
                intervention4.setDescription("Panne critique - arrêt d'urgence");
                intervention4.setLieu("Atelier 3");
                intervention4.setUrgence("Haute");
                intervention4.setStatut("En attente");
                intervention4.setDatePrevue(LocalDateTime.now().withHour(16).withMinute(0));
                intervention4.setEstimatedDuration("4h");
                interventionRepository.save(intervention4);
                
                System.out.println("✅ Interventions de test créées pour le technicien");
            } else {
                System.out.println("ℹ️ Interventions existent déjà");
            }
            
            System.out.println("=== Initialisation terminée ===");
        };
    }
}
