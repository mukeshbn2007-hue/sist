package com.time.approvalworkflow.service;

import com.time.approvalworkflow.dto.LoginRequestDTO;
import com.time.approvalworkflow.dto.LoginResponseDTO;
import com.time.approvalworkflow.exception.ForbiddenException;
import com.time.approvalworkflow.exception.UnauthorizedException;
import com.time.approvalworkflow.model.User;
import com.time.approvalworkflow.repository.UserRepository;
import com.time.approvalworkflow.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Checks e-mail and password and hands out a signed token.
 */
@Service
public class AuthService {

    private static final String BAD_CREDENTIALS = "Invalid email or password";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditService auditService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService,
                       AuditService auditService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.auditService = auditService;
    }

    public LoginResponseDTO login(LoginRequestDTO request) {
        String email = request.getEmail().trim().toLowerCase();
        // The same message for "no such user" and "wrong password", so the API does not reveal which e-mails exist.
        User user = userRepository.findByEmail(email).orElseThrow(() -> new UnauthorizedException(BAD_CREDENTIALS));
        if (user.getPasswordHash() == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException(BAD_CREDENTIALS);
        }
        if (!user.isActive()) {
            throw new ForbiddenException("This account is deactivated");
        }
        auditService.log(user, "USER_LOGIN", "USER", user.getId(), null);
        return new LoginResponseDTO(jwtService.generateToken(user), "Bearer", jwtService.getExpirationSeconds(),
                user.getId(), user.getName(), user.getRole().name());
    }
}
