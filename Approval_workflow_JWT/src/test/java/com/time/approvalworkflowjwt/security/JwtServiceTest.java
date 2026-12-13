package com.time.approvalworkflowjwt.security;

import com.time.approvalworkflowjwt.model.Role;
import com.time.approvalworkflowjwt.model.User;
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
import java.util.Base64;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private static final String SECRET = "unit-test-secret-key-with-at-least-32-chars";
    private static final String ISSUER = "approval-workflow-jwt";
    private static final Instant NOW = Instant.parse("2026-12-13T10:00:00Z");

    private User priya;
    private JwtService service;

    @BeforeEach
    void setUp() {
        priya = new User("u-priya", "Priya Sharma", "priya@approvalflow.test", "hash", Role.ADMIN, NOW);
        service = serviceAt(NOW, SECRET, ISSUER);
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
    void everyTokenHasItsOwnId() {
        String first = service.parse(service.generateToken(priya)).getId();
        String second = service.parse(service.generateToken(priya)).getId();

        assertNotEquals(first, second);
    }

    @Test
    void token_expiresAfterConfiguredMinutes() {
        String token = service.generateToken(priya);

        service = serviceAt(NOW.plus(Duration.ofMinutes(59)), SECRET, ISSUER);
        assertEquals("u-priya", service.parse(token).getSubject());

        service = serviceAt(NOW.plus(Duration.ofMinutes(61)), SECRET, ISSUER);
        assertThrows(ExpiredJwtException.class, () -> service.parse(token));
    }

    @Test
    void tamperedPayload_isRejected() {
        String[] parts = service.generateToken(priya).split("\\.");
        String forgedPayload = Base64.getUrlEncoder().withoutPadding().encodeToString(
                ("{\"sub\":\"u-other\",\"role\":\"ADMIN\",\"iss\":\"" + ISSUER + "\"}").getBytes(StandardCharsets.UTF_8));

        String forged = parts[0] + "." + forgedPayload + "." + parts[2];

        assertThrows(JwtException.class, () -> service.parse(forged));
    }

    @Test
    void tokenSignedWithAnotherSecret_isRejected() {
        String foreign = serviceAt(NOW, "a-completely-different-secret-of-32-chars!", ISSUER).generateToken(priya);

        assertThrows(JwtException.class, () -> service.parse(foreign));
    }

    @Test
    void tokenFromAnotherIssuer_isRejected() {
        String foreign = serviceAt(NOW, SECRET, "someone-else").generateToken(priya);

        assertThrows(JwtException.class, () -> service.parse(foreign));
    }

    @Test
    void unsignedToken_isRejected() {
        String unsigned = Jwts.builder().setSubject("u-priya").setIssuer(ISSUER)
                .setExpiration(Date.from(NOW.plus(Duration.ofHours(1)))).compact();

        assertThrows(JwtException.class, () -> service.parse(unsigned));
    }

    @Test
    void secretShorterThan32Bytes_failsAtStartup() {
        assertThrows(IllegalStateException.class, () -> serviceAt(NOW, "too-short", ISSUER));
    }
}
