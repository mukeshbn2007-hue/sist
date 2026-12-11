package com.time.approvalworkflow;

import com.time.approvalworkflow.repository.ApprovalRequestRepository;
import com.time.approvalworkflow.repository.AuditLogRepository;
import com.time.approvalworkflow.repository.UserRepository;
import com.time.approvalworkflow.repository.WorkflowConfigRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.mongodb.core.MongoTemplate;

/**
 * Loads the whole Spring context without a MongoDB server: the Mongo auto-configuration is switched off and
 * the repositories and MongoTemplate are mocked.
 */
@SpringBootTest(properties = {
        "spring.autoconfigure.exclude="
                + "org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.data.mongo.MongoRepositoriesAutoConfiguration"
})
class ApprovalWorkflowApplicationTests {

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private ApprovalRequestRepository approvalRequestRepository;

    @MockBean
    private AuditLogRepository auditLogRepository;

    @MockBean
    private WorkflowConfigRepository workflowConfigRepository;

    @MockBean
    private MongoTemplate mongoTemplate;

    @Test
    void contextLoads() {
    }
}
