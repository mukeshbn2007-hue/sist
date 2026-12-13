package com.time.approvalworkflowjwt.config;

import com.time.approvalworkflowjwt.model.Role;
import com.time.approvalworkflowjwt.model.User;
import com.time.approvalworkflowjwt.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;

/**
 * Adds three sample users on the first start. Their demo password is Welcome@123 (stored as a BCrypt hash).
 * For learning only: change it or remove this class before any real use.
 */
@Configuration
public class DataInitializer {

    public static final String DEMO_PASSWORD = "Welcome@123";

    @Bean
    public CommandLineRunner seedUsers(UserRepository userRepository, PasswordEncoder encoder, Clock clock) {
        return args -> {
            if (userRepository.count() == 0) {
                String hash = encoder.encode(DEMO_PASSWORD);
                userRepository.save(new User(null, "Priya Sharma", "priya@approvalflow.test", hash, Role.ADMIN, clock.instant()));
                userRepository.save(new User(null, "Ravi Kumar", "ravi@approvalflow.test", hash, Role.APPROVER, clock.instant()));
                userRepository.save(new User(null, "Asha Nair", "asha@approvalflow.test", hash, Role.USER, clock.instant()));
            }
        };
    }
}
