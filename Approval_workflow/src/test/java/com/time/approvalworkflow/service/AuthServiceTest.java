package com.time.approvalworkflow.service;

import com.time.approvalworkflow.dto.LoginRequestDTO;
import com.time.approvalworkflow.dto.LoginResponseDTO;
import com.time.approvalworkflow.exception.ForbiddenException;
import com.time.approvalworkflow.exception.UnauthorizedException;
import com.time.approvalworkflow.model.Role;
import com.time.approvalworkflow.model.User;
import com.time.approvalworkflow.repository.UserRepository;
import com.time.approvalworkflow.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuditService auditService;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private AuthService service;
    private User asha;

    @BeforeEach
    void setUp() {
        service = new AuthService(userRepository, encoder, jwtService, auditService);
        Instant now = Instant.parse("2026-12-11T05:00:00Z");
        asha = new User("u-asha", "Asha Nair", "asha@approvalflow.test", Role.USER, true, 0, now, now);
        asha.setPasswordHash(encoder.encode("Welcome@123"));
    }

    @Test
    void login_withCorrectPassword_returnsToken() {
        when(userRepository.findByEmail("asha@approvalflow.test")).thenReturn(Optional.of(asha));
        when(jwtService.generateToken(asha)).thenReturn("signed-token");
        when(jwtService.getExpirationSeconds()).thenReturn(3600L);

        LoginResponseDTO result = service.login(new LoginRequestDTO(" Asha@ApprovalFlow.test ", "Welcome@123"));

        assertEquals("signed-token", result.getAccessToken());
        assertEquals("Bearer", result.getTokenType());
        assertEquals(3600, result.getExpiresInSeconds());
        assertEquals("u-asha", result.getUserId());
        assertEquals("USER", result.getRole());
    }

    @Test
    void login_withWrongPassword_isUnauthorized() {
        when(userRepository.findByEmail("asha@approvalflow.test")).thenReturn(Optional.of(asha));

        UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                () -> service.login(new LoginRequestDTO("asha@approvalflow.test", "wrong")));

        assertEquals("Invalid email or password", ex.getMessage());
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void login_withUnknownEmail_givesTheSameMessageAsWrongPassword() {
        when(userRepository.findByEmail("nobody@x.test")).thenReturn(Optional.empty());

        UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                () -> service.login(new LoginRequestDTO("nobody@x.test", "whatever")));

        assertEquals("Invalid email or password", ex.getMessage());
    }

    @Test
    void login_whenUserHasNoPasswordHash_isUnauthorized() {
        asha.setPasswordHash(null);
        when(userRepository.findByEmail("asha@approvalflow.test")).thenReturn(Optional.of(asha));

        assertThrows(UnauthorizedException.class,
                () -> service.login(new LoginRequestDTO("asha@approvalflow.test", "Welcome@123")));
    }

    @Test
    void login_deactivatedAccountWithCorrectPassword_isForbidden() {
        asha.setActive(false);
        when(userRepository.findByEmail("asha@approvalflow.test")).thenReturn(Optional.of(asha));

        assertThrows(ForbiddenException.class,
                () -> service.login(new LoginRequestDTO("asha@approvalflow.test", "Welcome@123")));
        verify(jwtService, never()).generateToken(any());
    }
}
