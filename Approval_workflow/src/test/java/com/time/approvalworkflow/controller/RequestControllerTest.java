package com.time.approvalworkflow.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.time.approvalworkflow.dto.RequestInputDTO;
import com.time.approvalworkflow.exception.BusinessRuleException;
import com.time.approvalworkflow.exception.ForbiddenException;
import com.time.approvalworkflow.exception.UnauthorizedException;
import com.time.approvalworkflow.model.ApprovalRequest;
import com.time.approvalworkflow.model.Category;
import com.time.approvalworkflow.model.Priority;
import com.time.approvalworkflow.model.RequestStatus;
import com.time.approvalworkflow.model.Role;
import com.time.approvalworkflow.model.User;
import com.time.approvalworkflow.model.UserRef;
import com.time.approvalworkflow.service.RequestWorkflowService;
import com.time.approvalworkflow.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RequestController.class)
class RequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RequestWorkflowService workflowService;

    @MockBean
    private UserService userService;

    private User asha;

    @BeforeEach
    void setUp() {
        Instant now = Instant.parse("2026-12-11T05:00:00Z");
        asha = new User("u-asha", "Asha Nair", "asha@approvalflow.test", Role.USER, true, 0, now, now);
        when(userService.requireActiveUser("u-asha")).thenReturn(asha);
    }

    private ApprovalRequest sampleRequest() {
        ApprovalRequest request = new ApprovalRequest();
        request.setRequestNo("REQ-2026-000001");
        request.setTitle("Licence renewal");
        request.setCategory(Category.IT);
        request.setPriority(Priority.HIGH);
        request.setStatus(RequestStatus.DRAFT);
        request.setCreatedBy(new UserRef("u-asha", "Asha Nair"));
        request.setCreatedAt(Instant.parse("2026-12-11T05:00:00Z"));
        return request;
    }

    @Test
    void create_returnsCreated() throws Exception {
        when(workflowService.createRequest(any(User.class), any(RequestInputDTO.class))).thenReturn(sampleRequest());
        RequestInputDTO body = new RequestInputDTO("Licence renewal", "Renew 12 seats", Category.IT, Priority.HIGH);

        mockMvc.perform(post("/api/requests")
                        .header("X-User-Id", "u-asha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.requestNo").value("REQ-2026-000001"))
                .andExpect(jsonPath("$.data.status").value("DRAFT"));
    }

    @Test
    void create_invalidBody_returnsBadRequest() throws Exception {
        RequestInputDTO body = new RequestInputDTO("", null, null, null);

        mockMvc.perform(post("/api/requests")
                        .header("X-User-Id", "u-asha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void list_withoutUserHeader_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/requests"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void list_withUnknownUser_returnsUnauthorized() throws Exception {
        when(userService.requireActiveUser("ghost")).thenThrow(new UnauthorizedException("Unknown user: ghost"));

        mockMvc.perform(get("/api/requests").header("X-User-Id", "ghost"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void submit_whenLimitReached_returnsConflict() throws Exception {
        when(workflowService.submitRequest(asha, "REQ-2026-000001"))
                .thenThrow(new BusinessRuleException("Active request limit reached"));

        mockMvc.perform(post("/api/requests/REQ-2026-000001/submit").header("X-User-Id", "u-asha"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Active request limit reached"));
    }

    @Test
    void get_someoneElsesRequest_returnsForbidden() throws Exception {
        when(workflowService.getRequest(asha, "REQ-2026-000009"))
                .thenThrow(new ForbiddenException("You are not allowed to see request REQ-2026-000009"));

        mockMvc.perform(get("/api/requests/REQ-2026-000009").header("X-User-Id", "u-asha"))
                .andExpect(status().isForbidden());
    }

    @Test
    void reject_passesTheReasonToTheService() throws Exception {
        when(workflowService.decide(eq(asha), eq("REQ-2026-000001"), eq(false), eq("Budget exceeded")))
                .thenReturn(sampleRequest());

        mockMvc.perform(post("/api/requests/REQ-2026-000001/reject")
                        .header("X-User-Id", "u-asha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Budget exceeded\"}"))
                .andExpect(status().isOk());

        verify(workflowService).decide(asha, "REQ-2026-000001", false, "Budget exceeded");
    }
}
