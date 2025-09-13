package com.intelliroute.ticket.config;

import com.intelliroute.common.enums.UserStatus;
import com.intelliroute.common.model.Permission;
import com.intelliroute.common.model.Role;
import com.intelliroute.common.model.User;
import com.intelliroute.common.repository.RoleRepository;
import com.intelliroute.common.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    @Transactional
    public CommandLineRunner initializeData() {
        return args -> {
            // Create permissions
            Permission viewTickets = createPermissionIfNotExists("VIEW_TICKETS", "View support tickets");
            Permission createTicket = createPermissionIfNotExists("CREATE_TICKET", "Create new support tickets");
            Permission updateTicket = createPermissionIfNotExists("UPDATE_TICKET", "Update existing tickets");
            Permission deleteTicket = createPermissionIfNotExists("DELETE_TICKET", "Delete tickets");
            
            Permission viewUsers = createPermissionIfNotExists("VIEW_USERS", "View user accounts");
            Permission createUser = createPermissionIfNotExists("CREATE_USER", "Create new user accounts");
            Permission updateUser = createPermissionIfNotExists("UPDATE_USER", "Update user accounts");
            Permission deleteUser = createPermissionIfNotExists("DELETE_USER", "Delete user accounts");
            
            Permission viewDepartments = createPermissionIfNotExists("VIEW_DEPARTMENTS", "View departments");
            Permission manageDepartments = createPermissionIfNotExists("MANAGE_DEPARTMENTS", "Manage departments");
            
            // Create roles with permissions
            Role adminRole = createRoleIfNotExists("ROLE_ADMIN", "Administrator", 
                Arrays.asList(
                    viewTickets, createTicket, updateTicket, deleteTicket,
                    viewUsers, createUser, updateUser, deleteUser,
                    viewDepartments, manageDepartments
                )
            );
            
            Role supportRole = createRoleIfNotExists("ROLE_SUPPORT", "Support Agent", 
                Arrays.asList(
                    viewTickets, createTicket, updateTicket,
                    viewUsers, viewDepartments
                )
            );
            
            Role userRole = createRoleIfNotExists("ROLE_USER", "Regular User", 
                Arrays.asList(
                    viewTickets, createTicket
                )
            );
            
            // Create admin user if not exists
            if (!userRepository.existsByEmail("admin@intelliroute.com")) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setEmployeeId("ADMIN001");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setFirstName("System");
                admin.setLastName("Administrator");
                admin.setEmail("admin@intelliroute.com");
                admin.setStatus(UserStatus.ACTIVE);
                admin.setRoles(new HashSet<>(Arrays.asList(adminRole)));
                
                userRepository.save(admin);
            }
        };
    }
    
    private Permission createPermissionIfNotExists(String name, String description) {
        return roleRepository.findPermissionByName(name)
            .orElseGet(() -> {
                Permission permission = new Permission();
                permission.setName(name);
                permission.setDescription(description);
                return roleRepository.save(permission);
            });
    }
    
    private Role createRoleIfNotExists(String name, String description, Iterable<Permission> permissions) {
        return roleRepository.findByName(name)
            .orElseGet(() -> {
                Role role = new Role();
                role.setName(name);
                role.setDescription(description);
                
                Set<Permission> permissionSet = new HashSet<>();
                permissions.forEach(permissionSet::add);
                role.setPermissions(permissionSet);
                
                return roleRepository.save(role);
            });
    }
}
