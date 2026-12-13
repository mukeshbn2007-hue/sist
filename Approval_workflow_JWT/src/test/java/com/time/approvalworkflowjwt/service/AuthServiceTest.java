package com.time.approvalworkflowjwt.service;

import com.time.approvalworkflowjwt.dto.LoginRequestDTO;
import com.time.approvalworkflowjwt.dto.RegisterRequestDTO;
import com.time.approvalworkflowjwt.exception.BusinessRuleException;
import com.time.approvalworkflowjwt.exception.UnauthorizedException;
import com.time.approvalworkflowjwt.model.RevokedToken;
import com.time.approvalworkflowjwt.model.Role;
import com.time.approvalworkflowjwt.model.User;
import com.time.approvalworkflowjwt.repository.RevokedTokenRepository;
import com.time.approvalworkflowjwt.repository.UserRepository;
import com.time.approvalworkflowjwt.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.MalformedJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-13T10:00:00Z");

    @Mock
    private UserRepository userRepository;
    @Mock
    private JwtService jwtService;
    @Mock
    private RevokedTokenRepository revokedTokenRepository;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private AuthService service;

    @BeforeEach
    void setUp() {
        service = serviceWithRoleSelection(true);
    }

    private AuthService serviceWithRoleSelection(boolean allowed) {
        return new AuthService(userRepository, encoder, jwtService, revokedTokenRepository,
                Clock.fixed(NOW, ZoneOffset.UTC), allowed);
    }

    private RegisterRequestDTO registration(Role role) {
        RegisterRequestDTO dto = new RegisterRequestDTO();
        dto.setName(" Asha Nair ");
        dto.setEmail(" Asha@ApprovalFlow.test ");
        dto.setPassword("Welcome@123");
        dto.setRole(role);
        return dto;
    }

    private User storedUser() {
        return new User("u-asha", "Asha Nair", "asha@approvalflow.test", encoder.encode("Welcome@123"), Role.USER, NOW);
    }

    @Test
    void register_storesABcryptHashNeverThePlainPassword() {
        when(userRepository.existsByEmail("asha@approvalflow.test")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        User saved = service.register(registration(null));

        assertTrue(saved.getPasswordHash().startsWith("$2"), "expected a BCrypt hash");
        assertNotEquals("Welcome@123", saved.getPasswordHash());
        assertTrue(encoder.matches("Welcome@123", saved.getPasswordHash()));
        assertEquals("asha@approvalflow.test", saved.getEmail());
        assertEquals("Asha Nair", saved.getName());
        assertEquals(Role.USER, saved.getRole());
        assertEquals(NOW, saved.getCreatedAt());
    }

    @Test
    void register_withRoleSelectionOn_usesTheRequestedRole() {
        when(userRepository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        assertEquals(Role.APPROVER, service.register(registration(Role.APPROVER)).getRole());
    }

    @Test
    void register_withRoleSelectionOff_alwaysCreatesAPlainUser() {
        service = serviceWithRoleSelection(false);
        when(userRepository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        assertEquals(Role.USER, service.register(registration(Role.ADMIN)).getRole());
    }

    @Test
    void register_duplicateEmail_isConflict() {
        when(userRepository.existsByEmail("asha@approvalflow.test")).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> service.register(registration(null)));
        verify(userRepository, never()).save(any());
    }

    @Test
    void login_withCorrectPassword_returnsTheUser() {
        when(userRepository.findByEmail("asha@approvalflow.test")).thenReturn(Optional.of(storedUser()));

        User user = service.login(new LoginRequestDTO() {{ setEmail(" ASHA@approvalflow.test "); setPassword("Welcome@123"); }});

        assertEquals("u-asha", user.getId());
    }

    @Test
    void login_withWrongPassword_andUnknownEmail_giveTheSameMessage() {
        when(userRepository.findByEmail("asha@approvalflow.test")).thenReturn(Optional.of(storedUser()));
        when(userRepository.findByEmail("nobody@x.test")).thenReturn(Optional.empty());
        LoginRequestDTO wrong = new LoginRequestDTO();
        wrong.setEmail("asha@approvalflow.test");
        wrong.setPassword("nope");
        LoginRequestDTO unknown = new LoginRequestDTO();
        unknown.setEmail("nobody@x.test");
        unknown.setPassword("whatever");

        UnauthorizedException first = assertThrows(UnauthorizedException.class, () -> service.login(wrong));
        UnauthorizedException second = assertThrows(UnauthorizedException.class, () -> service.login(unknown));

        assertEquals("Invalid email or password", first.getMessage());
        assertEquals(first.getMessage(), second.getMessage());
    }

    @Test
    void logout_remembersTheTokenIdUntilItExpires() {
        Claims claims = mock(Claims.class);
        Date expiry = Date.from(NOW.plusSeconds(3600));
        when(claims.getId()).thenReturn("jti-1");
        when(claims.getExpiration()).thenReturn(expiry);
        when(jwtService.parse("tok")).thenReturn(claims);

        service.logout("tok");

        ArgumentCaptor<RevokedToken> saved = ArgumentCaptor.forClass(RevokedToken.class);
        verify(revokedTokenRepository).save(saved.capture());
        assertEquals("jti-1", saved.getValue().getId());
        assertEquals(expiry, saved.getValue().getExpiresAt());
    }

    @Test
    void logout_withNoTokenOrABadToken_doesNothing() {
        when(jwtService.parse("garbage")).thenThrow(new MalformedJwtException("bad"));

        service.logout(null);
        service.logout("garbage");

        verify(revokedTokenRepository, never()).save(any());
    }
}
