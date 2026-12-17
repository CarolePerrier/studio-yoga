package com.openclassrooms.starterjwt.security.jwt;

import com.openclassrooms.starterjwt.security.services.UserDetailsServiceImpl;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
public class AuthTokenFilter extends OncePerRequestFilter {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtUtils jwtUtils;
    private final UserDetailsServiceImpl userDetailsService;

    public AuthTokenFilter(
            JwtUtils jwtUtils,
            UserDetailsServiceImpl userDetailsService) {

        this.jwtUtils = jwtUtils;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        try {
            String jwt = parseJwt(request);

            if (jwt != null) {

                String username =
                        this.jwtUtils.validateAndExtractUsername(jwt);

                if (!StringUtils.hasText(username)) {
                    throw new JwtException("JWT subject is missing");
                }

                authenticateUser(username, request);
            }

        } catch (ExpiredJwtException e) {
            SecurityContextHolder.clearContext();

            log.warn("JWT token is expired");

        } catch (JwtException | IllegalArgumentException e) {
            SecurityContextHolder.clearContext();

            log.warn("JWT token is invalid");

        } catch (AuthenticationException e) {
            SecurityContextHolder.clearContext();

            log.warn("JWT authentication failed");

        } catch (RuntimeException e) {
            SecurityContextHolder.clearContext();

            log.error("Unexpected JWT authentication error", e);

            throw e;
        }

        filterChain.doFilter(request, response);
    }

    private void authenticateUser(
            String username,
            HttpServletRequest request) {

        UserDetails userDetails =
                this.userDetailsService.loadUserByUsername(username);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        authentication.setDetails(
                new WebAuthenticationDetailsSource()
                        .buildDetails(request));

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);
    }

    private String parseJwt(HttpServletRequest request) {

        String headerAuth = request.getHeader(AUTHORIZATION_HEADER);

        if (StringUtils.hasText(headerAuth)
                && headerAuth.startsWith(BEARER_PREFIX)) {

            return headerAuth.substring(BEARER_PREFIX.length());
        }

        return null;
    }
}
