package com.inventry.config;

import com.inventry.enums.RoleEnum;
import com.inventry.model.Role;
import com.inventry.model.User;
import com.inventry.repository.RoleRepository;
import com.inventry.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

@Configuration
public class DataInitializer {

    @Value("${app.admin.username}")
    private String adminUsername;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Bean
    public CommandLineRunner dataLoader(
            RoleRepository roleRepository,
            UserRepository userRepository,
            PasswordEncoder encoder) {

        return args -> {

            System.out.println("🔧 Running DataInitializer...");

            for (RoleEnum roleEnum : RoleEnum.values()) {
                roleRepository.findByName(roleEnum)
                        .orElseGet(() -> roleRepository.save(new Role(null, roleEnum)));
            }

            Role adminRole = roleRepository.findByName(RoleEnum.ROLE_ADMIN)
                    .orElseThrow();

            Optional<User> existingAdminByUsername = userRepository.findByUsername(adminUsername);
            Optional<User> existingAdminByEmail = userRepository.findByEmail(adminEmail);

            if (existingAdminByUsername.isEmpty() && existingAdminByEmail.isEmpty()) {
                User admin = new User();
                admin.setName("Admin");
                admin.setUsername(adminUsername);
                admin.setEmail(adminEmail);
                admin.setPassword(encoder.encode(adminPassword));
                admin.setRoles(Set.of(adminRole));

                userRepository.save(admin);
                System.out.println("Default admin user created from properties file.");
            } else {
                System.out.println("Admin user already exists. Skipping creation.");
            }
        };
    }
}
