package com.time.approvalworkflow.controller;

import com.time.approvalworkflow.exception.BusinessRuleException;
import com.time.approvalworkflow.model.ApprovalRequest;
import com.time.approvalworkflow.model.RequestStatus;
import com.time.approvalworkflow.service.RequestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RequestController.class)
class RequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RequestService requestService;

    private ApprovalRequest request(RequestStatus status) {
        ApprovalRequest request = new ApprovalRequest();
        request.setId("r-1");
        request.setTitle("Laptop");
        request.setStatus(status);
        return request;
    }

    @Test
    void create_returnsCreated() throws Exception {
        when(requestService.create(any())).thenReturn(request(RequestStatus.PENDING));

        mockMvc.perform(post("/api/requests").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Laptop\",\"requestedBy\":\"u-asha\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value("r-1"))
                .andExpect(jsonPath("$.data.status").value("PENDING"));
    }

    @Test
    void create_withoutTitle_isBadRequest() throws Exception {
        mockMvc.perform(post("/api/requests").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"requestedBy\":\"u-asha\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.data.title").exists());
    }

    @Test
    void approve_worksWithPutPatchAndPost() throws Exception {
        when(requestService.approve(eq("r-1"), any())).thenReturn(request(RequestStatus.APPROVED));
        String body = "{\"approverId\":\"u-ravi\",\"comment\":\"ok\"}";

        mockMvc.perform(put("/api/requests/r-1/approve").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("APPROVED"));
        mockMvc.perform(patch("/api/requests/r-1/approve").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/requests/r-1/approve").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
    }

    @Test
    void approve_whenAlreadyDecided_isConflict() throws Exception {
        when(requestService.approve(eq("r-1"), any())).thenThrow(new BusinessRuleException("already decided"));

        mockMvc.perform(put("/api/requests/r-1/approve").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"approverId\":\"u-ravi\"}"))
                .andExpect(status().isConflict());
    }
}
