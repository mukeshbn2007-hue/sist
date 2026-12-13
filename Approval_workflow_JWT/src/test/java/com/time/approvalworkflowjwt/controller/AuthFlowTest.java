package com.time.approvalworkflowjwt.controller;

import com.time.approvalworkflowjwt.dto.LoginRequestDTO;
import com.time.approvalworkflowjwt.exception.ForbiddenException;
import com.time.approvalworkflowjwt.model.ApprovalRequest;
import com.time.approvalworkflowjwt.model.RequestStatus;
import com.time.approvalworkflowjwt.model.Role;
import com.time.approvalworkflowjwt.model.User;
import com.time.approvalworkflowjwt.repository.RevokedTokenRepository;
import com.time.approvalworkflowjwt.repository.UserRepository;
import com.time.approvalworkflowjwt.security.JwtService;
import com.time.approvalworkflowjwt.security.RestAccessDeniedHandler;
import com.time.approvalworkflowjwt.security.RestAuthenticationEntryPoint;
import com.time.approvalworkflowjwt.security.SecurityConfig;
import com.time.approvalworkflowjwt.service.AuthService;
import com.time.approvalworkflowjwt.service.RequestService;
import com.time.approvalworkflowjwt.service.UserService;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import javax.servlet.http.Cookie;
import java.time.Instant;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The whole HTTP flow through the real security filter chain: register, login (cookie), profile, logout, requests.
 */
@WebMvcTest({AuthController.class, UserController.class, RequestController.class})
@Import({SecurityConfig.class, RestAuthenticationEntryPoint.class, RestAccessDeniedHandler.class})
class AuthFlowTest {

    private static final Instant NOW = Instant.parse("2026-12-13T10:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;
    @MockBean
    private JwtService jwtService;
    @MockBean
    private UserService userService;
    @MockBean
    private RequestService requestService;
    @MockBean
    private UserRepository userRepository;
    @MockBean
    private RevokedTokenRepository revokedTokenRepository;

    private User asha;

    @BeforeEach
    void setUp() {
        asha = new User("u-asha", "Asha Nair", "asha@approvalflow.test", "$2a$10$secret-hash", Role.USER, NOW);
        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn("u-asha");
        when(claims.getId()).thenReturn("jti-1");
        when(jwtService.parse("tok")).thenReturn(claims);
        when(userRepository.findById("u-asha")).thenReturn(Optional.of(asha));
        when(jwtService.getExpirationSeconds()).thenReturn(3600L);
    }

    @Test
    void register_returnsCreated_andNeverShowsThePasswordOrItsHash() throws Exception {
        when(authService.register(any())).thenReturn(asha);

        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Asha Nair\",\"email\":\"asha@approvalflow.test\",\"password\":\"Welcome@123\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.email").value("asha@approvalflow.test"))
                .andExpect(jsonPath("$.data.password").doesNotExist())
                .andExpect(jsonPath("$.data.passwordHash").doesNotExist());
    }

    @Test
    void register_withAShortPassword_isBadRequest() throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Asha\",\"email\":\"asha@approvalflow.test\",\"password\":\"short\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data.password").exists());
    }

    @Test
    void login_setsAnHttpOnlyStrictCookie() throws Exception {
        when(authService.login(any())).thenReturn(asha);
        when(jwtService.generateToken(asha)).thenReturn("tok");

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"asha@approvalflow.test\",\"password\":\"Welcome@123\"}"))
                .andExpect(status().isOk())
                .andExpect(cookie().value("jwt", "tok"))
                .andExpect(cookie().httpOnly("jwt", true))
                .andExpect(cookie().maxAge("jwt", 3600))
                .andExpect(header().string("Set-Cookie", containsString("SameSite=Strict")))
                .andExpect(jsonPath("$.data.user.email").value("asha@approvalflow.test"))
                .andExpect(jsonPath("$.data.user.passwordHash").doesNotExist());
    }

    @Test
    void login_acceptsUsernameInPlaceOfEmail() throws Exception {
        when(authService.login(any())).thenReturn(asha);
        when(jwtService.generateToken(asha)).thenReturn("tok");

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"asha@approvalflow.test\",\"password\":\"Welcome@123\"}"))
                .andExpect(status().isOk());

        ArgumentCaptor<LoginRequestDTO> sent = ArgumentCaptor.forClass(LoginRequestDTO.class);
        verify(authService).login(sent.capture());
        assertEquals("asha@approvalflow.test", sent.getValue().getEmail());
    }

    @Test
    void login_withoutAnyEmail_isBadRequest() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"password\":\"Welcome@123\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void profile_withTheCookie_returnsTheLoggedInUser() throws Exception {
        mockMvc.perform(get("/api/users/profile").cookie(new Cookie("jwt", "tok")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("asha@approvalflow.test"))
                .andExpect(jsonPath("$.data.role").value("USER"))
                .andExpect(jsonPath("$.data.passwordHash").doesNotExist());
    }

    @Test
    void profile_withABearerHeader_alsoWorks() throws Exception {
        mockMvc.perform(get("/api/users/profile").header("Authorization", "Bearer tok"))
                .andExpect(status().isOk());
    }

    @Test
    void profile_withoutAToken_isUnauthorized() throws Exception {
        mockMvc.perform(get("/api/users/profile"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void profile_withABadToken_saysInvalidToken() throws Exception {
        when(jwtService.parse("garbage")).thenThrow(new io.jsonwebtoken.MalformedJwtException("bad"));

        mockMvc.perform(get("/api/users/profile").cookie(new Cookie("jwt", "garbage")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid token"));
    }

    @Test
    void profile_afterLogout_isUnauthorized() throws Exception {
        when(revokedTokenRepository.existsById("jti-1")).thenReturn(true);

        mockMvc.perform(get("/api/users/profile").cookie(new Cookie("jwt", "tok")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(containsString("logged out")));
    }

    @Test
    void logout_revokesTheTokenAndClearsTheCookie() throws Exception {
        mockMvc.perform(post("/api/auth/logout").cookie(new Cookie("jwt", "tok")))
                .andExpect(status().isOk())
                .andExpect(cookie().maxAge("jwt", 0))
                .andExpect(cookie().httpOnly("jwt", true));

        verify(authService).logout("tok");
    }

    @Test
    void logout_withoutLogin_stillSucceeds() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isOk())
                .andExpect(cookie().maxAge("jwt", 0));
    }

    @Test
    void createRequest_asTheLoggedInUser_returnsCreated() throws Exception {
        ApprovalRequest created = new ApprovalRequest();
        created.setId("r-1");
        created.setStatus(RequestStatus.PENDING);
        when(requestService.create(any(User.class), any())).thenReturn(created);

        mockMvc.perform(post("/api/requests").cookie(new Cookie("jwt", "tok")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Laptop\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("PENDING"));

        ArgumentCaptor<User> actor = ArgumentCaptor.forClass(User.class);
        verify(requestService).create(actor.capture(), any());
        assertEquals("u-asha", actor.getValue().getId());
    }

    @Test
    void createRequest_withoutAToken_isUnauthorized() throws Exception {
        mockMvc.perform(post("/api/requests").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Laptop\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void approve_asAPlainUser_isForbidden() throws Exception {
        when(requestService.approve(any(User.class), eq("r-1"), any()))
                .thenThrow(new ForbiddenException("Only an APPROVER or ADMIN can decide requests"));

        mockMvc.perform(put("/api/requests/r-1/approve").cookie(new Cookie("jwt", "tok")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(not(containsString("secret"))));
    }

    @Test
    void approve_withNoBody_isAccepted() throws Exception {
        ApprovalRequest approved = new ApprovalRequest();
        approved.setId("r-1");
        approved.setStatus(RequestStatus.APPROVED);
        when(requestService.approve(any(User.class), eq("r-1"), any())).thenReturn(approved);

        mockMvc.perform(put("/api/requests/r-1/approve").cookie(new Cookie("jwt", "tok")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"));
    }
}
