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
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Clock;

/**
 * Register, check a login and log out.
 */
@Service
public class AuthService {

    private static final String BAD_CREDENTIALS = "Invalid email or password";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RevokedTokenRepository revokedTokenRepository;
    private final Clock clock;
    private final boolean allowRoleSelection;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService,
                       RevokedTokenRepository revokedTokenRepository, Clock clock,
                       @Value("${app.registration.allow-role-selection:false}") boolean allowRoleSelection) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.revokedTokenRepository = revokedTokenRepository;
        this.clock = clock;
        this.allowRoleSelection = allowRoleSelection;
    }

    public User register(RegisterRequestDTO input) {
        String email = input.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new BusinessRuleException("A user with email " + email + " already exists");
        }
        Role role = allowRoleSelection && input.getRole() != null ? input.getRole() : Role.USER;
        User user = new User(null, input.getName().trim(), email, passwordEncoder.encode(input.getPassword()),
                role, clock.instant());
        return userRepository.save(user);
    }

    /** Checks the e-mail and password. The same message for "no such user" and "wrong password". */
    public User login(LoginRequestDTO input) {
        User user = userRepository.findByEmail(input.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new UnauthorizedException(BAD_CREDENTIALS));
        if (user.getPasswordHash() == null || !passwordEncoder.matches(input.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException(BAD_CREDENTIALS);
        }
        return user;
    }

    /** Remembers the token id until the token would have expired anyway. A missing or bad token is ignored. */
    public void logout(String token) {
        if (token == null) {
            return;
        }
        try {
            Claims claims = jwtService.parse(token);
            revokedTokenRepository.save(new RevokedToken(claims.getId(), claims.getExpiration()));
        } catch (JwtException | IllegalArgumentException ex) {
            // already invalid or expired: nothing to revoke
        }
    }
}
