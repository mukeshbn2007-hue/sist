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

import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Seeds the sample users and the workflow settings (same data as the Stage 2 lab) when the collections are empty.
 */
@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedWorkflowData(UserRepository userRepository,
                                              WorkflowConfigRepository configRepository, Clock clock) {
        return args -> {
            Instant now = clock.instant();
            if (userRepository.count() == 0) {
                save(userRepository, "6744b0a1f1a2b3c4d5e6f001", "Priya Sharma", "admin@approvalflow.test", Role.ADMIN, true, now);
                save(userRepository, "6744b0a1f1a2b3c4d5e6f002", "Ravi Kumar", "ravi.reviewer@approvalflow.test", Role.REVIEWER, true, now);
                save(userRepository, "6744b0a1f1a2b3c4d5e6f003", "Meena Iyer", "meena.reviewer@approvalflow.test", Role.REVIEWER, true, now);
                save(userRepository, "6744b0a1f1a2b3c4d5e6f004", "Asha Nair", "asha@approvalflow.test", Role.USER, true, now);
                save(userRepository, "6744b0a1f1a2b3c4d5e6f005", "Karthik Raj", "karthik@approvalflow.test", Role.USER, true, now);
                save(userRepository, "6744b0a1f1a2b3c4d5e6f006", "Divya Menon", "divya@approvalflow.test", Role.USER, true, now);
                save(userRepository, "6744b0a1f1a2b3c4d5e6f007", "Suresh Babu", "suresh@approvalflow.test", Role.USER, false, now);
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
                      boolean active, Instant now) {
        repository.save(new User(id, name, email, role, active, 0, now, now));
    }
}
