package com.time.approvalworkflow.security;

import com.time.approvalworkflow.model.Role;
import com.time.approvalworkflow.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private static final String SECRET = "unit-test-secret-key-with-at-least-32-chars";
    private static final Instant NOW = Instant.parse("2026-12-11T05:00:00Z");

    private User priya;
    private JwtService service;

    @BeforeEach
    void setUp() {
        priya = new User("u-priya", "Priya Sharma", "admin@approvalflow.test", Role.ADMIN, true, 0, NOW, NOW);
        service = serviceAt(NOW, SECRET, "approval-workflow-api");
    }

    private JwtService serviceAt(Instant instant, String secret, String issuer) {
        return new JwtService(secret, 60, issuer, Clock.fixed(instant, ZoneOffset.UTC));
    }

    @Test
    void token_roundTrip_keepsSubjectRoleAndName() {
        Claims claims = service.parse(service.generateToken(priya));

        assertEquals("u-priya", claims.getSubject());
        assertEquals("ADMIN", claims.get("role", String.class));
        assertEquals("Priya Sharma", claims.get("name", String.class));
    }

    @Test
    void token_expiresAfterConfiguredMinutes() {
        String token = service.generateToken(priya);

        // 59 minutes later it is still good, 61 minutes later it is not
        service = serviceAt(NOW.plus(Duration.ofMinutes(59)), SECRET, "approval-workflow-api");
        assertEquals("u-priya", service.parse(token).getSubject());

        service = serviceAt(NOW.plus(Duration.ofMinutes(61)), SECRET, "approval-workflow-api");
        assertThrows(ExpiredJwtException.class, () -> service.parse(token));
    }

    @Test
    void tamperedPayload_isRejected() {
        String[] parts = service.generateToken(priya).split("\\.");
        String forgedPayload = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(
                "{\"sub\":\"u-other\",\"role\":\"ADMIN\",\"iss\":\"approval-workflow-api\"}".getBytes(StandardCharsets.UTF_8));

        String forged = parts[0] + "." + forgedPayload + "." + parts[2];

        assertThrows(JwtException.class, () -> service.parse(forged));
    }

    @Test
    void tokenSignedWithAnotherSecret_isRejected() {
        String foreign = serviceAt(NOW, "a-completely-different-secret-of-32-chars!", "approval-workflow-api")
                .generateToken(priya);

        assertThrows(JwtException.class, () -> service.parse(foreign));
    }

    @Test
    void tokenFromAnotherIssuer_isRejected() {
        String foreign = serviceAt(NOW, SECRET, "someone-else").generateToken(priya);

        assertThrows(JwtException.class, () -> service.parse(foreign));
    }

    @Test
    void unsignedToken_isRejected() {
        String unsigned = Jwts.builder().setSubject("u-priya").setIssuer("approval-workflow-api")
                .setExpiration(Date.from(NOW.plus(Duration.ofHours(1)))).compact();

        assertThrows(JwtException.class, () -> service.parse(unsigned));
    }

    @Test
    void garbage_isRejected() {
        assertThrows(JwtException.class, () -> service.parse("not-a-jwt"));
    }

    @Test
    void secretShorterThan32Bytes_failsAtStartup() {
        assertThrows(IllegalStateException.class, () -> serviceAt(NOW, "too-short", "approval-workflow-api"));
    }

    @Test
    void expirationSeconds_isMinutesTimes60() {
        assertEquals(3600, service.getExpirationSeconds());
    }
}
