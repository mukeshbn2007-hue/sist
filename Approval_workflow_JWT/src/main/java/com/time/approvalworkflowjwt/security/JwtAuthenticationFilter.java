package com.time.approvalworkflowjwt.security;

import com.time.approvalworkflowjwt.model.User;
import com.time.approvalworkflowjwt.repository.RevokedTokenRepository;
import com.time.approvalworkflowjwt.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.Optional;

/**
 * Runs once per request, before the controller. The token comes from the HttpOnly cookie or from an
 * "Authorization: Bearer" header. If it is valid and not logged out, the user is loaded from MongoDB and put into the
 * security context, so controllers can ask for the logged-in user. Otherwise nothing is set and Spring Security answers 401.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    public static final String AUTH_ERROR_ATTRIBUTE = "auth.error";
    private static final String BEARER = "Bearer ";

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final RevokedTokenRepository revokedTokenRepository;
    private final String cookieName;

    public JwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository,
                                   RevokedTokenRepository revokedTokenRepository, String cookieName) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.revokedTokenRepository = revokedTokenRepository;
        this.cookieName = cookieName;
    }

    /** The Bearer header wins; otherwise the cookie. Returns null when the request carries no token. */
    public static String resolveToken(HttpServletRequest request, String cookieName) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith(BEARER)) {
            return header.substring(BEARER.length()).trim();
        }
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if (cookieName.equals(cookie.getName()) && !cookie.getValue().isEmpty()) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String token = resolveToken(request, cookieName);
        if (token != null) {
            try {
                Claims claims = jwtService.parse(token);
                if (revokedTokenRepository.existsById(claims.getId())) {
                    request.setAttribute(AUTH_ERROR_ATTRIBUTE, "Token has been logged out, please log in again");
                } else {
                    // Reload the user: a changed role or a deleted account takes effect at once, not at token expiry.
                    Optional<User> user = userRepository.findById(claims.getSubject());
                    if (user.isPresent()) {
                        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                                user.get(), null,
                                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.get().getRole()))));
                    } else {
                        request.setAttribute(AUTH_ERROR_ATTRIBUTE, "Invalid token");
                    }
                }
            } catch (ExpiredJwtException ex) {
                request.setAttribute(AUTH_ERROR_ATTRIBUTE, "Token expired, please log in again");
            } catch (JwtException | IllegalArgumentException ex) {
                request.setAttribute(AUTH_ERROR_ATTRIBUTE, "Invalid token");
            }
        }
        chain.doFilter(request, response);
    }
}
