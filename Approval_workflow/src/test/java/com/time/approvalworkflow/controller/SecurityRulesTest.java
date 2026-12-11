package com.time.approvalworkflow.controller;

import com.time.approvalworkflow.dto.LoginResponseDTO;
import com.time.approvalworkflow.exception.UnauthorizedException;
import com.time.approvalworkflow.model.Role;
import com.time.approvalworkflow.model.User;
import com.time.approvalworkflow.security.JwtService;
import com.time.approvalworkflow.security.RestAccessDeniedHandler;
import com.time.approvalworkflow.security.RestAuthenticationEntryPoint;
import com.time.approvalworkflow.security.SecurityConfig;
import com.time.approvalworkflow.service.AuditService;
import com.time.approvalworkflow.service.AuthService;
import com.time.approvalworkflow.service.RequestWorkflowService;
import com.time.approvalworkflow.service.UserService;
import com.time.approvalworkflow.service.WorkflowConfigService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The security rules end to end through the real filter chain: who gets 401, 403 and 200.
 */
@WebMvcTest({AuthController.class, AdminController.class, UserController.class})
@Import({SecurityConfig.class, RestAuthenticationEntryPoint.class, RestAccessDeniedHandler.class})
class SecurityRulesTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;
    @MockBean
    private JwtService jwtService;
    @MockBean
    private UserService userService;
    @MockBean
    private WorkflowConfigService configService;
    @MockBean
    private AuditService auditService;
    @MockBean
    private RequestWorkflowService workflowService;

    private void tokenFor(String token, String userId, Role role, boolean active) {
        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn(userId);
        when(jwtService.parse(token)).thenReturn(claims);
        Instant now = Instant.parse("2026-12-11T05:00:00Z");
        if (active) {
            when(userService.requireActiveUser(userId))
                    .thenReturn(new User(userId, "Name", userId + "@x.test", role, true, 0, now, now));
        } else {
            when(userService.requireActiveUser(userId)).thenThrow(new UnauthorizedException("Account is deactivated"));
        }
    }

    @Test
    void login_isPublic_andReturnsTheToken() throws Exception {
        when(authService.login(any())).thenReturn(
                new LoginResponseDTO("signed-token", "Bearer", 3600, "u-asha", "Asha Nair", "USER"));

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"asha@approvalflow.test\",\"password\":\"Welcome@123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").value("signed-token"))
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"));
    }

    @Test
    void login_withBlankFields_isBadRequest() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_withWrongPassword_isUnauthorizedJson() throws Exception {
        when(authService.login(any())).thenThrow(new UnauthorizedException("Invalid email or password"));

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"asha@approvalflow.test\",\"password\":\"nope\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void protectedEndpoint_withoutToken_isUnauthorizedJson() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void protectedEndpoint_withGarbageToken_saysInvalidToken() throws Exception {
        when(jwtService.parse("garbage")).thenThrow(new MalformedJwtException("bad"));

        mockMvc.perform(get("/api/users").header("Authorization", "Bearer garbage"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid token"));
    }

    @Test
    void protectedEndpoint_withExpiredToken_saysExpired() throws Exception {
        when(jwtService.parse("old")).thenThrow(new ExpiredJwtException(null, null, "expired"));

        mockMvc.perform(get("/api/users").header("Authorization", "Bearer old"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Token expired, please log in again"));
    }

    @Test
    void validToken_ofDeactivatedUser_isUnauthorized() throws Exception {
        tokenFor("t-suresh", "u-suresh", Role.USER, false);

        mockMvc.perform(get("/api/users").header("Authorization", "Bearer t-suresh"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validToken_reachesTheEndpoint() throws Exception {
        tokenFor("t-asha", "u-asha", Role.USER, true);

        mockMvc.perform(get("/api/users").header("Authorization", "Bearer t-asha"))
                .andExpect(status().isOk());
    }

    @Test
    void nonAdmin_cannotReadAuditLogs() throws Exception {
        tokenFor("t-asha", "u-asha", Role.USER, true);

        mockMvc.perform(get("/api/audit-logs").param("entityId", "REQ-1").header("Authorization", "Bearer t-asha"))
                .andExpect(status().isForbidden());
    }
}
