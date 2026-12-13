package com.time.approvalworkflow.service;

import com.time.approvalworkflow.dto.DecisionDTO;
import com.time.approvalworkflow.dto.RequestInputDTO;
import com.time.approvalworkflow.exception.BadRequestException;
import com.time.approvalworkflow.exception.BusinessRuleException;
import com.time.approvalworkflow.exception.ForbiddenException;
import com.time.approvalworkflow.exception.ResourceNotFoundException;
import com.time.approvalworkflow.model.ApprovalRequest;
import com.time.approvalworkflow.model.RequestStatus;
import com.time.approvalworkflow.model.Role;
import com.time.approvalworkflow.model.User;
import com.time.approvalworkflow.repository.ApprovalRequestRepository;
import com.time.approvalworkflow.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.UpdateDefinition;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RequestServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-13T10:00:00Z");

    @Mock
    private ApprovalRequestRepository requestRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private MongoTemplate mongoTemplate;

    private RequestService service;
    private User asha;
    private User ravi;
    private User priya;

    @BeforeEach
    void setUp() {
        service = new RequestService(requestRepository, userRepository, mongoTemplate,
                Clock.fixed(NOW, ZoneOffset.UTC));
        asha = new User("u-asha", "Asha Nair", "asha@approvalflow.test", Role.USER, NOW);
        ravi = new User("u-ravi", "Ravi Kumar", "ravi@approvalflow.test", Role.APPROVER, NOW);
        priya = new User("u-priya", "Priya Sharma", "priya@approvalflow.test", Role.ADMIN, NOW);
    }

    private ApprovalRequest pendingRequestBy(String userId) {
        ApprovalRequest request = new ApprovalRequest();
        request.setId("r-1");
        request.setRequestedBy(userId);
        request.setStatus(RequestStatus.PENDING);
        return request;
    }

    private DecisionDTO decision(String approverId, String comment) {
        DecisionDTO dto = new DecisionDTO();
        dto.setApproverId(approverId);
        dto.setComment(comment);
        return dto;
    }

    @Test
    void create_savesAPendingRequestForTheUser() {
        RequestInputDTO input = new RequestInputDTO();
        input.setTitle("  Laptop  ");
        input.setRequestedBy("u-asha");
        when(userRepository.findById("u-asha")).thenReturn(Optional.of(asha));
        when(requestRepository.save(any(ApprovalRequest.class))).thenAnswer(call -> call.getArgument(0));

        ApprovalRequest saved = service.create(input);

        assertEquals("Laptop", saved.getTitle());
        assertEquals(RequestStatus.PENDING, saved.getStatus());
        assertEquals("u-asha", saved.getRequestedBy());
        assertEquals(NOW, saved.getCreatedAt());
    }

    @Test
    void create_forUnknownUser_isNotFound() {
        RequestInputDTO input = new RequestInputDTO();
        input.setRequestedBy("ghost");
        when(userRepository.findById("ghost")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.create(input));
        verify(requestRepository, never()).save(any());
    }

    @Test
    void approve_byApprover_writesTheDecisionWithOneGuardedUpdate() {
        ApprovalRequest decided = pendingRequestBy("u-asha");
        decided.setStatus(RequestStatus.APPROVED);
        when(userRepository.findById("u-ravi")).thenReturn(Optional.of(ravi));
        when(requestRepository.findById("r-1")).thenReturn(Optional.of(pendingRequestBy("u-asha")));
        when(mongoTemplate.findAndModify(any(Query.class), any(UpdateDefinition.class),
                any(FindAndModifyOptions.class), eq(ApprovalRequest.class))).thenReturn(decided);

        ApprovalRequest result = service.approve("r-1", decision("u-ravi", "ok"));

        assertEquals(RequestStatus.APPROVED, result.getStatus());
        ArgumentCaptor<Query> query = ArgumentCaptor.forClass(Query.class);
        verify(mongoTemplate).findAndModify(query.capture(), any(UpdateDefinition.class),
                any(FindAndModifyOptions.class), eq(ApprovalRequest.class));
        // the filter must hold the status rule, not only the id
        assertEquals(RequestStatus.PENDING, query.getValue().getQueryObject().get("status"));
    }

    @Test
    void approve_whenAlreadyDecided_isConflict() {
        when(userRepository.findById("u-ravi")).thenReturn(Optional.of(ravi));
        when(requestRepository.findById("r-1")).thenReturn(Optional.of(pendingRequestBy("u-asha")));
        when(mongoTemplate.findAndModify(any(Query.class), any(UpdateDefinition.class),
                any(FindAndModifyOptions.class), eq(ApprovalRequest.class))).thenReturn(null);

        assertThrows(BusinessRuleException.class, () -> service.approve("r-1", decision("u-ravi", null)));
    }

    @Test
    void approve_byPlainUser_isForbidden() {
        when(userRepository.findById("u-asha")).thenReturn(Optional.of(asha));

        assertThrows(ForbiddenException.class, () -> service.approve("r-1", decision("u-asha", null)));
        verify(mongoTemplate, never()).findAndModify(any(Query.class), any(UpdateDefinition.class),
                any(FindAndModifyOptions.class), eq(ApprovalRequest.class));
    }

    @Test
    void approve_ownRequestAsApprover_isForbidden() {
        when(userRepository.findById("u-ravi")).thenReturn(Optional.of(ravi));
        when(requestRepository.findById("r-1")).thenReturn(Optional.of(pendingRequestBy("u-ravi")));

        assertThrows(ForbiddenException.class, () -> service.approve("r-1", decision("u-ravi", null)));
    }

    @Test
    void approve_ownRequestAsAdmin_isAllowed() {
        ApprovalRequest decided = pendingRequestBy("u-priya");
        decided.setStatus(RequestStatus.APPROVED);
        when(userRepository.findById("u-priya")).thenReturn(Optional.of(priya));
        when(requestRepository.findById("r-1")).thenReturn(Optional.of(pendingRequestBy("u-priya")));
        when(mongoTemplate.findAndModify(any(Query.class), any(UpdateDefinition.class),
                any(FindAndModifyOptions.class), eq(ApprovalRequest.class))).thenReturn(decided);

        assertEquals(RequestStatus.APPROVED, service.approve("r-1", decision("u-priya", null)).getStatus());
    }

    @Test
    void reject_withoutComment_isBadRequest() {
        assertThrows(BadRequestException.class, () -> service.reject("r-1", decision("u-ravi", "  ")));
    }

    @Test
    void get_unknownRequest_isNotFound() {
        when(requestRepository.findById("nope")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.get("nope"));
    }
}
