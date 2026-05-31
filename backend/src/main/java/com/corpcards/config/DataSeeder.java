//to automatically create demo users
package com.corpcards.config;

import com.corpcards.modules.identity.entity.User;
import com.corpcards.modules.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataSeeder {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder; //to hash plain text password

    @Bean
    public CommandLineRunner seedData() {
        return args -> {
            seedUser("Admin User",       "admin@corpcards.com",      "Admin@123",    User.UserRole.ADMIN);
            seedUser("Employee User",    "employee@corpcards.com",   "Pass@123",     User.UserRole.EMPLOYEE);
            seedUser("Manager User",     "manager@corpcards.com",    "Manager@123",  User.UserRole.MANAGER);
            seedUser("Corp Admin",       "corpadmin@corpcards.com",  "CorpAdmin@123",User.UserRole.CORP_ADMIN);
            seedUser("Issuer Ops",       "issuerops@corpcards.com",  "Issuer@123",   User.UserRole.ISSUER_OPS);
            seedUser("Finance User",     "finance@corpcards.com",    "Finance@123",  User.UserRole.FINANCE);
            seedUser("Compliance User",  "compliance@corpcards.com", "Comply@123",   User.UserRole.COMPLIANCE);

            log.info("=== CorpCards Backend Started ===");
            log.info("Swagger: http://localhost:8082/api/swagger-ui.html");
            log.info("--- Demo Credentials ---");
            log.info("ADMIN:      admin@corpcards.com      / Admin@123");
            log.info("EMPLOYEE:   employee@corpcards.com   / Pass@123");
            log.info("MANAGER:    manager@corpcards.com    / Manager@123");
            log.info("CORP_ADMIN: corpadmin@corpcards.com  / CorpAdmin@123");
            log.info("ISSUER_OPS: issuerops@corpcards.com  / Issuer@123");
            log.info("FINANCE:    finance@corpcards.com    / Finance@123");
            log.info("COMPLIANCE: compliance@corpcards.com / Comply@123");
        };
    }

    private void seedUser(String name, String email, String password, User.UserRole role) {
        if (!userRepository.existsByEmailAndDeletedFalse(email)) {
            userRepository.save(User.builder()
                    .name(name).email(email)
                    .passwordHash(passwordEncoder.encode(password))
                    .role(role).status(User.UserStatus.ACTIVE)
                    .build());
            log.info("Seeded: {} / {}", email, password);
        }
    }
}
