package com.time.usermanagement.config;

import com.time.usermanagement.model.Role;
import com.time.usermanagement.model.User;
import com.time.usermanagement.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Seeds sample users into the in-memory database on application startup.
 */
@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedUsers(UserRepository userRepository) {
        return args -> {
            if (userRepository.count() == 0) {
                userRepository.save(new User(null, "admin", "System Administrator",
                        "admin@timefsd.com", "+91-9876543210", Role.ADMIN, true));
                userRepository.save(new User(null, "mukesh", "Mukesh Kumar",
                        "mukesh@timefsd.com", "+91-9876501234", Role.USER, true));
                userRepository.save(new User(null, "ananya", "Ananya Sharma",
                        "ananya@timefsd.com", "+91-9123456789", Role.MANAGER, true));
            }
        };
    }
}
