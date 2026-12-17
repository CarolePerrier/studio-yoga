package com.openclassrooms.starterjwt.security.jwt;

import com.openclassrooms.starterjwt.security.services.UserDetailsImpl;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtUtils {

    private final SecretKey signingKey;
    private final long jwtExpirationMs;
    private final JwtParser jwtParser;

    public JwtUtils(
            @Value("${oc.app.jwtSecret}") String jwtSecret,
            @Value("${oc.app.jwtExpirationMs}") long jwtExpirationMs) {

        this.signingKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(jwtSecret));

        this.jwtExpirationMs = jwtExpirationMs;

        this.jwtParser = Jwts.parser()
                .verifyWith(this.signingKey)
                .build();
    }

    public String generateJwtToken(Authentication authentication) {

        UserDetailsImpl userPrincipal =
                (UserDetailsImpl) authentication.getPrincipal();

        Instant now = Instant.now();

        return Jwts.builder()
                .subject(userPrincipal.getUsername())
                .issuedAt(Date.from(now))
                .expiration(Date.from(
                        now.plusMillis(this.jwtExpirationMs)))
                .signWith(this.signingKey, Jwts.SIG.HS512)
                .compact();
    }

    public String validateAndExtractUsername(String token) {

        return this.jwtParser
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
}
