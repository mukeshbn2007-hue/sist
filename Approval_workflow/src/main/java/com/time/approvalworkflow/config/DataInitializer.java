package com.time.approvalworkflow.config;

import com.time.approvalworkflow.model.Role;
import com.time.approvalworkflow.model.User;
import com.time.approvalworkflow.model.UserRef;
import com.time.approvalworkflow.model.WorkflowConfig;
import com.time.approvalworkflow.repository.UserRepository;
import com.time.approvalworkflow.repository.WorkflowConfigRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Seeds the sample users and the workflow settings (same data as the Stage 2 lab) when the collections are empty.
 */
@Configuration
public class DataInitializer {

    /** Demo password of every seeded user. For learning only: change it, or seed real users, outside a classroom. */
    public static final String DEMO_PASSWORD = "Welcome@123";

    @Bean
    public CommandLineRunner seedWorkflowData(UserRepository userRepository,
                                              WorkflowConfigRepository configRepository,
                                              PasswordEncoder passwordEncoder, Clock clock) {
        return args -> {
            Instant now = clock.instant();
            String demoHash = passwordEncoder.encode(DEMO_PASSWORD);
            if (userRepository.count() == 0) {
                save(userRepository, "6744b0a1f1a2b3c4d5e6f001", "Priya Sharma", "admin@approvalflow.test", Role.ADMIN, true, demoHash, now);
                save(userRepository, "6744b0a1f1a2b3c4d5e6f002", "Ravi Kumar", "ravi.reviewer@approvalflow.test", Role.REVIEWER, true, demoHash, now);
                save(userRepository, "6744b0a1f1a2b3c4d5e6f003", "Meena Iyer", "meena.reviewer@approvalflow.test", Role.REVIEWER, true, demoHash, now);
                save(userRepository, "6744b0a1f1a2b3c4d5e6f004", "Asha Nair", "asha@approvalflow.test", Role.USER, true, demoHash, now);
                save(userRepository, "6744b0a1f1a2b3c4d5e6f005", "Karthik Raj", "karthik@approvalflow.test", Role.USER, true, demoHash, now);
                save(userRepository, "6744b0a1f1a2b3c4d5e6f006", "Divya Menon", "divya@approvalflow.test", Role.USER, true, demoHash, now);
                save(userRepository, "6744b0a1f1a2b3c4d5e6f007", "Suresh Babu", "suresh@approvalflow.test", Role.USER, false, demoHash, now);
            }
            // Databases seeded before logins existed: give users without a password the demo password.
            for (User user : userRepository.findAll()) {
                if (user.getPasswordHash() == null) {
                    user.setPasswordHash(demoHash);
                    userRepository.save(user);
                }
            }
            if (!configRepository.existsById("WORKFLOW")) {
                WorkflowConfig config = new WorkflowConfig();
                config.setId("WORKFLOW");
                Map<String, Integer> sla = new LinkedHashMap<>();
                sla.put("CRITICAL", 8);
                sla.put("HIGH", 24);
                sla.put("MEDIUM", 48);
                sla.put("LOW", 72);
                config.setSlaHours(sla);
                config.setMaxActiveRequestsPerUser(1);
                config.setAutoCloseAfterDays(7);
                config.setArchiveAfterDays(30);
                config.setEscalationCheckMinutes(5);
                config.setUpdatedBy(new UserRef("6744b0a1f1a2b3c4d5e6f001", "Priya Sharma"));
                config.setUpdatedAt(now);
                configRepository.save(config);
            }
        };
    }

    private void save(UserRepository repository, String id, String name, String email, Role role,
                      boolean active, String passwordHash, Instant now) {
        User user = new User(id, name, email, role, active, 0, now, now);
        user.setPasswordHash(passwordHash);
        repository.save(user);
    }
}
