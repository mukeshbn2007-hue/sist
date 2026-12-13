package com.time.approvalworkflowjwt.security;

import com.time.approvalworkflowjwt.repository.RevokedTokenRepository;
import com.time.approvalworkflowjwt.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * The rules: register, login and logout are public, everything else needs a valid token.
 *
 * The API is stateless (no server session). CSRF protection is switched off because the cookie is SameSite=Strict,
 * so a browser never sends it along with a request that starts on another site.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService,
                                                   UserRepository userRepository,
                                                   RevokedTokenRepository revokedTokenRepository,
                                                   RestAuthenticationEntryPoint entryPoint,
                                                   RestAccessDeniedHandler accessDeniedHandler,
                                                   @Value("${app.jwt.cookie-name:jwt}") String cookieName) throws Exception {
        // The filter is created here and is NOT a bean: a Filter bean would also be registered a second time
        // in the servlet container outside the security chain.
        JwtAuthenticationFilter jwtFilter =
                new JwtAuthenticationFilter(jwtService, userRepository, revokedTokenRepository, cookieName);

        http.csrf().disable()
                .cors().and()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()
                .exceptionHandling()
                    .authenticationEntryPoint(entryPoint)
                    .accessDeniedHandler(accessDeniedHandler).and()
                .authorizeRequests()
                    .antMatchers("/api/auth/register", "/api/auth/login", "/api/auth/logout").permitAll()
                    .anyRequest().authenticated().and()
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
