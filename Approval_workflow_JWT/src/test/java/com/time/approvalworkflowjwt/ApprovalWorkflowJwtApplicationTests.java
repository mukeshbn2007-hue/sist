package com.time.approvalworkflowjwt;

import com.time.approvalworkflowjwt.repository.ApprovalRequestRepository;
import com.time.approvalworkflowjwt.repository.RevokedTokenRepository;
import com.time.approvalworkflowjwt.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.mongodb.core.MongoTemplate;

/**
 * Loads the whole Spring context (including the security chain) without a MongoDB server.
 */
@SpringBootTest(properties = {
        "spring.autoconfigure.exclude="
                + "org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.data.mongo.MongoRepositoriesAutoConfiguration"
})
class ApprovalWorkflowJwtApplicationTests {

    @MockBean
    private UserRepository userRepository;
    @MockBean
    private ApprovalRequestRepository approvalRequestRepository;
    @MockBean
    private RevokedTokenRepository revokedTokenRepository;
    @MockBean
    private MongoTemplate mongoTemplate;

    @Test
    void contextLoads() {
    }
}
