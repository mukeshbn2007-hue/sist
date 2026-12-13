package com.time.approvalworkflowjwt.security;

import com.time.approvalworkflowjwt.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/**
 * Creates and checks JSON Web Tokens.
 *
 * The token is a JWS (JSON Web Signature): header.payload.signature, signed with HMAC-SHA256 and a secret that only
 * the server knows. Anyone can READ the payload (it is only Base64 encoded), but nobody can change it without
 * the signature check failing. So no secrets go into the payload.
 */
@Service
public class JwtService {

    private final Key key;
    private final long expirationMinutes;
    private final String issuer;
    private final Clock clock;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-minutes:60}") long expirationMinutes,
                      @Value("${app.jwt.issuer:approval-workflow-jwt}") String issuer,
                      Clock clock) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("app.jwt.secret must be at least 32 characters (256 bits) for HS256");
        }
        this.key = Keys.hmacShaKeyFor(bytes);
        this.expirationMinutes = expirationMinutes;
        this.issuer = issuer;
        this.clock = clock;
    }

    /** sub = user id, jti = a unique token id (used to revoke it at logout), plus role, issue time and expiry. */
    public String generateToken(User user) {
        Instant now = clock.instant();
        return Jwts.builder()
                .setSubject(user.getId())
                .setId(UUID.randomUUID().toString())
                .setIssuer(issuer)
                .claim("role", user.getRole().name())
                .claim("name", user.getName())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plus(Duration.ofMinutes(expirationMinutes))))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Verifies the signature, the issuer and the expiry, and returns the payload.
     *
     * @throws JwtException if the token is malformed, unsigned, tampered with, expired or from another issuer
     */
    public Claims parse(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .requireIssuer(issuer)
                .setClock(() -> Date.from(clock.instant()))
                .build()
                .parseClaimsJws(token)       // only SIGNED tokens: "alg: none" is rejected
                .getBody();
    }

    public long getExpirationSeconds() {
        return expirationMinutes * 60;
    }
}
