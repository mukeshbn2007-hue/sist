package com.time.approvalworkflow.config;

import com.time.approvalworkflow.model.Role;
import com.time.approvalworkflow.model.User;
import com.time.approvalworkflow.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Adds three sample users on the first start so the API can be tried at once.
 */
@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedUsers(UserRepository userRepository, Clock clock) {
        return args -> {
            if (userRepository.count() == 0) {
                userRepository.save(new User(null, "Priya Sharma", "priya@approvalflow.test", Role.ADMIN, clock.instant()));
                userRepository.save(new User(null, "Ravi Kumar", "ravi@approvalflow.test", Role.APPROVER, clock.instant()));
                userRepository.save(new User(null, "Asha Nair", "asha@approvalflow.test", Role.USER, clock.instant()));
            }
        };
    }
}
