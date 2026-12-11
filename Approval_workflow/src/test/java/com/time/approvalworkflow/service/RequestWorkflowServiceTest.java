package com.time.approvalworkflow.service;

import com.time.approvalworkflow.dto.RequestInputDTO;
import com.time.approvalworkflow.exception.BadRequestException;
import com.time.approvalworkflow.exception.BusinessRuleException;
import com.time.approvalworkflow.exception.ForbiddenException;
import com.time.approvalworkflow.model.ApprovalRequest;
import com.time.approvalworkflow.model.Category;
import com.time.approvalworkflow.model.Counter;
import com.time.approvalworkflow.model.Priority;
import com.time.approvalworkflow.model.RequestStatus;
import com.time.approvalworkflow.model.Role;
import com.time.approvalworkflow.model.Sla;
import com.time.approvalworkflow.model.User;
import com.time.approvalworkflow.model.UserRef;
import com.time.approvalworkflow.model.WorkflowConfig;
import com.time.approvalworkflow.repository.ApprovalRequestRepository;
import com.time.approvalworkflow.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.UpdateDefinition;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RequestWorkflowServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-11T05:00:00Z");

    @Mock
    private MongoTemplate mongoTemplate;
    @Mock
    private ApprovalRequestRepository requestRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private WorkflowConfigService configService;
    @Mock
    private AuditService auditService;

    private RequestWorkflowService service;
    private User asha;
    private User ravi;
    private User priya;

    @BeforeEach
    void setUp() {
        service = new RequestWorkflowService(mongoTemplate, requestRepository, userRepository, configService,
                auditService, Clock.fixed(NOW, ZoneOffset.UTC));
        asha = new User("u-asha", "Asha Nair", "asha@approvalflow.test", Role.USER, true, 0, NOW, NOW);
        ravi = new User("u-ravi", "Ravi Kumar", "ravi.reviewer@approvalflow.test", Role.REVIEWER, true, 0, NOW, NOW);
        priya = new User("u-priya", "Priya Sharma", "admin@approvalflow.test", Role.ADMIN, true, 0, NOW, NOW);
    }

    private WorkflowConfig config(int max) {
        WorkflowConfig config = new WorkflowConfig();
        config.setId("WORKFLOW");
        Map<String, Integer> sla = new LinkedHashMap<>();
        sla.put("CRITICAL", 8);
        sla.put("HIGH", 24);
        sla.put("MEDIUM", 48);
        sla.put("LOW", 72);
        config.setSlaHours(sla);
        config.setMaxActiveRequestsPerUser(max);
        return config;
    }

    private ApprovalRequest draftOwnedBy(User owner) {
        ApprovalRequest request = new ApprovalRequest();
        request.setId("r1");
        request.setRequestNo("REQ-2026-000001");
        request.setTitle("Licence renewal");
        request.setCategory(Category.IT);
        request.setPriority(Priority.HIGH);
        request.setStatus(RequestStatus.DRAFT);
        request.setCreatedBy(new UserRef(owner.getId(), owner.getName()));
        return request;
    }

    private void stubFindAndModifyReturningUser(User result) {
        when(mongoTemplate.findAndModify(any(Query.class), any(UpdateDefinition.class),
                any(FindAndModifyOptions.class), eq(User.class))).thenReturn(result);
    }

    private void stubFindAndModifyReturningRequest(ApprovalRequest result) {
        when(mongoTemplate.findAndModify(any(Query.class), any(UpdateDefinition.class),
                any(FindAndModifyOptions.class), eq(ApprovalRequest.class))).thenReturn(result);
    }

    @Test
    void createRequest_generatesRequestNumberAndStartsAsDraft() {
        when(mongoTemplate.findAndModify(any(Query.class), any(UpdateDefinition.class),
                any(FindAndModifyOptions.class), eq(Counter.class))).thenReturn(new Counter("requestNo-2026", 14L));
        when(mongoTemplate.insert(any(ApprovalRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        RequestInputDTO dto = new RequestInputDTO("  Laptop purchase ", "Need a new laptop", Category.PROCUREMENT,
                Priority.MEDIUM);
        ApprovalRequest created = service.createRequest(asha, dto);

        assertEquals("REQ-2026-000014", created.getRequestNo());
        assertEquals("Laptop purchase", created.getTitle());
        assertEquals(RequestStatus.DRAFT, created.getStatus());
        assertEquals(1, created.getHistory().size());
        assertEquals("CREATED", created.getHistory().get(0).getAction());
        verify(auditService).log(eq(asha), eq("REQUEST_CREATED"), eq("REQUEST"), eq("REQ-2026-000014"), anyMap());
    }

    @Test
    void createRequest_byReviewer_isForbidden() {
        RequestInputDTO dto = new RequestInputDTO("Title", null, Category.IT, Priority.LOW);

        assertThrows(ForbiddenException.class, () -> service.createRequest(ravi, dto));
        verify(mongoTemplate, never()).insert(any(ApprovalRequest.class));
    }

    @Test
    void submitRequest_whenActiveLimitReached_throwsAndLeavesRequestUntouched() {
        when(configService.getConfig()).thenReturn(config(1));
        when(requestRepository.findByRequestNo("REQ-2026-000001")).thenReturn(Optional.of(draftOwnedBy(asha)));
        stubFindAndModifyReturningUser(null);

        assertThrows(BusinessRuleException.class, () -> service.submitRequest(asha, "REQ-2026-000001"));

        verify(mongoTemplate, never()).findAndModify(any(Query.class), any(UpdateDefinition.class),
                any(FindAndModifyOptions.class), eq(ApprovalRequest.class));
    }

    @Test
    void submitRequest_byAnotherUser_isForbidden() {
        when(configService.getConfig()).thenReturn(config(1));
        when(requestRepository.findByRequestNo("REQ-2026-000001")).thenReturn(Optional.of(draftOwnedBy(asha)));

        assertThrows(ForbiddenException.class, () -> service.submitRequest(priya, "REQ-2026-000001"));
        verify(mongoTemplate, never()).findAndModify(any(Query.class), any(UpdateDefinition.class),
                any(FindAndModifyOptions.class), eq(User.class));
    }

    @Test
    void submitRequest_success_assignsReviewerAndSla() {
        ApprovalRequest pending = draftOwnedBy(asha);
        pending.setStatus(RequestStatus.PENDING);
        pending.setAssignedReviewer(new UserRef(ravi.getId(), ravi.getName()));
        pending.setSla(new Sla(NOW.plusSeconds(24 * 3600), false, null));

        when(configService.getConfig()).thenReturn(config(1));
        when(requestRepository.findByRequestNo("REQ-2026-000001")).thenReturn(Optional.of(draftOwnedBy(asha)));
        stubFindAndModifyReturningUser(asha);
        when(userRepository.findByRoleAndActiveTrue(Role.REVIEWER)).thenReturn(Collections.singletonList(ravi));
        stubFindAndModifyReturningRequest(pending);

        ApprovalRequest result = service.submitRequest(asha, "REQ-2026-000001");

        assertEquals(RequestStatus.PENDING, result.getStatus());
        assertEquals("Ravi Kumar", result.getAssignedReviewer().getName());
        assertNotNull(result.getSla());
        verify(auditService).log(eq(asha), eq("REQUEST_SUBMITTED"), eq("REQUEST"), eq("REQ-2026-000001"), anyMap());
    }

    @Test
    void submitRequest_whenTransitionFails_givesTheReservedSlotBack() {
        when(configService.getConfig()).thenReturn(config(1));
        when(requestRepository.findByRequestNo("REQ-2026-000001")).thenReturn(Optional.of(draftOwnedBy(asha)));
        stubFindAndModifyReturningUser(asha);
        when(userRepository.findByRoleAndActiveTrue(Role.REVIEWER)).thenReturn(Collections.singletonList(ravi));
        stubFindAndModifyReturningRequest(null);

        assertThrows(BusinessRuleException.class, () -> service.submitRequest(asha, "REQ-2026-000001"));

        // compensation: the slot taken in step 1 is released again
        verify(mongoTemplate, times(1)).updateFirst(any(Query.class), any(UpdateDefinition.class), eq(User.class));
        verify(auditService, never()).log(any(), eq("REQUEST_SUBMITTED"), any(), any(), any());
    }

    @Test
    void decide_byUserRole_isForbidden() {
        assertThrows(ForbiddenException.class, () -> service.decide(asha, "REQ-2026-000001", true, null));
    }

    @Test
    void decide_rejectWithoutReason_isBadRequest() {
        assertThrows(BadRequestException.class, () -> service.decide(ravi, "REQ-2026-000001", false, "  "));
        verify(mongoTemplate, never()).findAndModify(any(Query.class), any(UpdateDefinition.class),
                any(FindAndModifyOptions.class), eq(ApprovalRequest.class));
    }

    @Test
    void decide_approve_releasesTheOwnersSlot() {
        ApprovalRequest approved = draftOwnedBy(asha);
        approved.setStatus(RequestStatus.APPROVED);
        stubFindAndModifyReturningRequest(approved);

        ApprovalRequest result = service.decide(ravi, "REQ-2026-000001", true, "Looks fine");

        assertEquals(RequestStatus.APPROVED, result.getStatus());
        verify(mongoTemplate).updateFirst(any(Query.class), any(UpdateDefinition.class), eq(User.class));
        verify(auditService).log(eq(ravi), eq("REQUEST_APPROVED"), eq("REQUEST"), eq("REQ-2026-000001"), anyMap());
    }

    @Test
    void escalateOverdue_marksOverduePendingRequests() {
        ApprovalRequest overdue = draftOwnedBy(asha);
        overdue.setStatus(RequestStatus.PENDING);
        overdue.setSla(new Sla(NOW.minusSeconds(3600), false, null));
        ApprovalRequest escalated = draftOwnedBy(asha);
        escalated.setStatus(RequestStatus.ESCALATED);
        escalated.setSla(new Sla(NOW.minusSeconds(3600), true, NOW));

        when(requestRepository.findByStatusAndSlaDueAtBeforeAndDeletedFalse(RequestStatus.PENDING, NOW))
                .thenReturn(Collections.singletonList(overdue));
        stubFindAndModifyReturningRequest(escalated);

        int count = service.escalateOverdue();

        assertEquals(1, count);
        verify(auditService).logSystem(eq("REQUEST_ESCALATED"), eq("REQUEST"), eq("REQ-2026-000001"), anyMap());
    }
}
