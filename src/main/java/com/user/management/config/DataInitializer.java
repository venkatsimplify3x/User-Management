package com.user.management.config;

import com.user.management.model.Role;
import com.user.management.model.User;
import com.user.management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Seeds a default ADMIN account on first startup if none exists.
 *
 * Default credentials (change immediately after first login):
 *   username : admin
 *   password : Admin@1234
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner seedAdminUser() {
        return args -> {
            if (!userRepository.existsByUsername("admin")) {
                User admin = User.builder()
                        .fullName("System Administrator")
                        .username("admin")
                        .email("admin@usermgmt.local")
                        .password(passwordEncoder.encode("Admin@1234"))
                        .role(Role.ADMIN)
                        .enabled(true)
                        .accountNonLocked(true)
                        .build();
                userRepository.save(admin);
                log.info("=== Default admin user created. Username: admin | Password: Admin@1234 ===");
                log.info("=== Change the default password immediately after first login!        ===");
            }
        };
    }
}
