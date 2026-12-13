package com.time.approvalworkflowjwt.service;

import com.time.approvalworkflowjwt.dto.DecisionDTO;
import com.time.approvalworkflowjwt.dto.RequestInputDTO;
import com.time.approvalworkflowjwt.exception.BadRequestException;
import com.time.approvalworkflowjwt.exception.BusinessRuleException;
import com.time.approvalworkflowjwt.exception.ForbiddenException;
import com.time.approvalworkflowjwt.exception.ResourceNotFoundException;
import com.time.approvalworkflowjwt.model.ApprovalRequest;
import com.time.approvalworkflowjwt.model.RequestStatus;
import com.time.approvalworkflowjwt.model.Role;
import com.time.approvalworkflowjwt.model.User;
import com.time.approvalworkflowjwt.repository.ApprovalRequestRepository;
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
    private MongoTemplate mongoTemplate;

    private RequestService service;
    private User asha;
    private User ravi;
    private User priya;

    @BeforeEach
    void setUp() {
        service = new RequestService(requestRepository, mongoTemplate, Clock.fixed(NOW, ZoneOffset.UTC));
        asha = new User("u-asha", "Asha Nair", "asha@approvalflow.test", "h", Role.USER, NOW);
        ravi = new User("u-ravi", "Ravi Kumar", "ravi@approvalflow.test", "h", Role.APPROVER, NOW);
        priya = new User("u-priya", "Priya Sharma", "priya@approvalflow.test", "h", Role.ADMIN, NOW);
    }

    private ApprovalRequest requestBy(String userId, RequestStatus status) {
        ApprovalRequest request = new ApprovalRequest();
        request.setId("r-1");
        request.setRequestedBy(userId);
        request.setStatus(status);
        return request;
    }

    private void guardedUpdateReturns(ApprovalRequest result) {
        when(mongoTemplate.findAndModify(any(Query.class), any(UpdateDefinition.class),
                any(FindAndModifyOptions.class), eq(ApprovalRequest.class))).thenReturn(result);
    }

    @Test
    void create_makesAPendingRequestOwnedByTheLoggedInUser() {
        RequestInputDTO input = new RequestInputDTO();
        input.setTitle("  Laptop ");
        when(requestRepository.save(any(ApprovalRequest.class))).thenAnswer(call -> call.getArgument(0));

        ApprovalRequest saved = service.create(asha, input);

        assertEquals("Laptop", saved.getTitle());
        assertEquals("u-asha", saved.getRequestedBy());
        assertEquals(RequestStatus.PENDING, saved.getStatus());
        assertEquals(NOW, saved.getCreatedAt());
    }

    @Test
    void list_forAUser_showsOnlyTheirOwnRequests() {
        when(requestRepository.findByRequestedByOrderByCreatedAtDesc("u-asha"))
                .thenReturn(Collections.singletonList(requestBy("u-asha", RequestStatus.PENDING)));

        assertEquals(1, service.list(asha, null).size());
        verify(requestRepository, never()).findAllByOrderByCreatedAtDesc();
    }

    @Test
    void list_forAnApprover_showsEveryRequest() {
        when(requestRepository.findByStatusOrderByCreatedAtDesc(RequestStatus.PENDING))
                .thenReturn(Collections.singletonList(requestBy("u-asha", RequestStatus.PENDING)));

        assertEquals(1, service.list(ravi, RequestStatus.PENDING).size());
    }

    @Test
    void get_someoneElsesRequestAsAUser_isForbidden() {
        when(requestRepository.findById("r-1")).thenReturn(Optional.of(requestBy("u-other", RequestStatus.PENDING)));

        assertThrows(ForbiddenException.class, () -> service.get(asha, "r-1"));
    }

    @Test
    void approve_byAnApprover_usesOneGuardedUpdateOnPendingRequests() {
        when(requestRepository.findById("r-1")).thenReturn(Optional.of(requestBy("u-asha", RequestStatus.PENDING)));
        guardedUpdateReturns(requestBy("u-asha", RequestStatus.APPROVED));

        ApprovalRequest result = service.approve(ravi, "r-1", null);

        assertEquals(RequestStatus.APPROVED, result.getStatus());
        org.mockito.ArgumentCaptor<Query> query = org.mockito.ArgumentCaptor.forClass(Query.class);
        verify(mongoTemplate).findAndModify(query.capture(), any(UpdateDefinition.class),
                any(FindAndModifyOptions.class), eq(ApprovalRequest.class));
        assertEquals(RequestStatus.PENDING, query.getValue().getQueryObject().get("status"));
    }

    @Test
    void approve_whenAlreadyDecided_isConflict() {
        when(requestRepository.findById("r-1")).thenReturn(Optional.of(requestBy("u-asha", RequestStatus.APPROVED)));
        guardedUpdateReturns(null);

        assertThrows(BusinessRuleException.class, () -> service.approve(ravi, "r-1", null));
    }

    @Test
    void approve_byAPlainUser_isForbidden() {
        assertThrows(ForbiddenException.class, () -> service.approve(asha, "r-1", null));
        verify(mongoTemplate, never()).findAndModify(any(Query.class), any(UpdateDefinition.class),
                any(FindAndModifyOptions.class), eq(ApprovalRequest.class));
    }

    @Test
    void approve_ownRequestAsApprover_isForbidden_butAnAdminMay() {
        when(requestRepository.findById("r-1")).thenReturn(Optional.of(requestBy("u-ravi", RequestStatus.PENDING)));
        assertThrows(ForbiddenException.class, () -> service.approve(ravi, "r-1", null));

        when(requestRepository.findById("r-2")).thenReturn(Optional.of(requestBy("u-priya", RequestStatus.PENDING)));
        guardedUpdateReturns(requestBy("u-priya", RequestStatus.APPROVED));
        assertEquals(RequestStatus.APPROVED, service.approve(priya, "r-2", null).getStatus());
    }

    @Test
    void reject_needsAComment() {
        DecisionDTO blank = new DecisionDTO();
        blank.setComment(" ");

        assertThrows(BadRequestException.class, () -> service.reject(ravi, "r-1", blank));
        assertThrows(BadRequestException.class, () -> service.reject(ravi, "r-1", null));
    }

    @Test
    void approve_unknownRequest_isNotFound() {
        when(requestRepository.findById("nope")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.approve(ravi, "nope", null));
    }
}
