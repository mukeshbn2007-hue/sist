package com.time.approvalworkflowjwt.controller;

import com.time.approvalworkflowjwt.dto.ApiResponse;
import com.time.approvalworkflowjwt.dto.LoginRequestDTO;
import com.time.approvalworkflowjwt.dto.LoginResponseDTO;
import com.time.approvalworkflowjwt.dto.RegisterRequestDTO;
import com.time.approvalworkflowjwt.model.User;
import com.time.approvalworkflowjwt.security.JwtAuthenticationFilter;
import com.time.approvalworkflowjwt.security.JwtService;
import com.time.approvalworkflowjwt.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.time.Duration;

/**
 * The public endpoints: register, login (sets the HttpOnly cookie) and logout (clears it and revokes the token).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final String cookieName;
    private final boolean cookieSecure;

    public AuthController(AuthService authService, JwtService jwtService,
                          @Value("${app.jwt.cookie-name:jwt}") String cookieName,
                          @Value("${app.jwt.cookie-secure:false}") boolean cookieSecure) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.cookieName = cookieName;
        this.cookieSecure = cookieSecure;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<User>> register(@Valid @RequestBody RegisterRequestDTO body) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Registered successfully", authService.register(body)));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponseDTO>> login(@Valid @RequestBody LoginRequestDTO body) {
        User user = authService.login(body);
        String token = jwtService.generateToken(user);
        ResponseCookie cookie = cookie(token, Duration.ofSeconds(jwtService.getExpirationSeconds()));
        LoginResponseDTO result = new LoginResponseDTO(token, "Bearer", jwtService.getExpirationSeconds(), user);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.ok("Login successful", result));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletRequest request) {
        authService.logout(JwtAuthenticationFilter.resolveToken(request, cookieName));
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO).toString())
                .body(ApiResponse.ok("Logged out", null));
    }

    private ResponseCookie cookie(String value, Duration maxAge) {
        return ResponseCookie.from(cookieName, value)
                .httpOnly(true)            // JavaScript on the page cannot read it
                .secure(cookieSecure)      // true when served over HTTPS
                .sameSite("Strict")        // not sent with requests that start on another site
                .path("/")
                .maxAge(maxAge)
                .build();
    }
}
