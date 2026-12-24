package com.openclassrooms.starterjwt.security.jwt;

import com.openclassrooms.starterjwt.security.services.UserDetailsImpl;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.DecodingException;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.SignatureException;
import io.jsonwebtoken.security.WeakKeyException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilsTest {

    private static final String EMAIL = "user@test.com";
    private static final long EXPIRATION_MS = 3_600_000L;

    private SecretKey signingKey;
    private String jwtSecret;
    private JwtUtils jwtUtils;
    private Authentication authentication;

    @BeforeEach
    void setUp() {

        signingKey = Jwts.SIG.HS512.key().build();

        jwtSecret = Encoders.BASE64.encode(
                signingKey.getEncoded()
        );

        jwtUtils = new JwtUtils(jwtSecret, EXPIRATION_MS);

        UserDetailsImpl userDetails = UserDetailsImpl.builder()
                .id(1L)
                .username(EMAIL)
                .firstName("Test")
                .lastName("User")
                .password("encoded-password")
                .admin(false)
                .build();

        authentication = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );
    }

    // ========================================
    // CONSTRUCTOR
    // ========================================

    @Test
    void shouldCreateJwtUtilsWithValidSecret() {

        assertDoesNotThrow(
                () -> new JwtUtils(jwtSecret, EXPIRATION_MS)
        );
    }

    @Test
    void shouldRejectInvalidBase64Secret() {

        assertThrows(
                DecodingException.class,
                () -> new JwtUtils("invalid@secret!", EXPIRATION_MS)
        );
    }

    @Test
    void shouldRejectWeakSecret() {

        String weakSecret = Encoders.BASE64.encode(new byte[16]);

        assertThrows(
                WeakKeyException.class,
                () -> new JwtUtils(weakSecret, EXPIRATION_MS)
        );
    }

    // ========================================
    // TOKEN GENERATION
    // ========================================

    @Test
    void shouldGenerateJwtToken() {

        // Act
        String token = jwtUtils.generateJwtToken(authentication);

        // Assert
        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void shouldGenerateTokenWithThreeParts() {

        // Act
        String token = jwtUtils.generateJwtToken(authentication);

        // Assert
        assertEquals(3, token.split("\\.").length);
    }

    @Test
    void shouldGenerateTokenWithHs512Algorithm() {

        // Act
        String token = jwtUtils.generateJwtToken(authentication);

        Jws<Claims> parsedToken = parseToken(token);

        // Assert
        assertEquals("HS512", parsedToken.getHeader().getAlgorithm());
    }

    @Test
    void shouldGenerateTokenWithCorrectSubject() {

        // Act
        String token = jwtUtils.generateJwtToken(authentication);

        Claims claims = parseToken(token).getPayload();

        // Assert
        assertEquals(EMAIL, claims.getSubject());
    }

    @Test
    void shouldGenerateTokenWithCorrectIssuedAt() {

        // Arrange
        Instant before = Instant.now();

        // Act
        String token = jwtUtils.generateJwtToken(authentication);

        Instant after = Instant.now();

        Instant issuedAt = parseToken(token)
                .getPayload()
                .getIssuedAt()
                .toInstant();

        // Assert
        assertFalse(issuedAt.isBefore(before.minusSeconds(1)));
        assertFalse(issuedAt.isAfter(after));
    }

    @Test
    void shouldGenerateTokenWithConfiguredExpiration() {

        // Act
        String token = jwtUtils.generateJwtToken(authentication);

        Claims claims = parseToken(token).getPayload();

        long actualExpirationMs =
                claims.getExpiration().getTime()
                        - claims.getIssuedAt().getTime();

        // Assert
        assertEquals(EXPIRATION_MS, actualExpirationMs);
    }

    // ========================================
    // TOKEN VALIDATION
    // ========================================

    @Test
    void shouldExtractUsernameFromValidToken() {

        // Arrange
        String token = jwtUtils.generateJwtToken(authentication);

        // Act
        String username = jwtUtils.validateAndExtractUsername(token);

        // Assert
        assertEquals(EMAIL, username);
    }

    @Test
    void shouldRejectExpiredToken() {

        // Arrange
        Instant now = Instant.now();

        String expiredToken = Jwts.builder()
                .subject(EMAIL)
                .issuedAt(Date.from(now.minusSeconds(120)))
                .expiration(Date.from(now.minusSeconds(60)))
                .signWith(signingKey, Jwts.SIG.HS512)
                .compact();

        // Act & Assert
        assertThrows(
                ExpiredJwtException.class,
                () -> jwtUtils.validateAndExtractUsername(expiredToken)
        );
    }

    @Test
    void shouldRejectTokenWithInvalidSignature() {

        // Arrange
        SecretKey anotherKey = Jwts.SIG.HS512.key().build();

        String token = Jwts.builder()
                .subject(EMAIL)
                .expiration(Date.from(
                        Instant.now().plusSeconds(3600)))
                .signWith(anotherKey, Jwts.SIG.HS512)
                .compact();

        // Act & Assert
        assertThrows(
                SignatureException.class,
                () -> jwtUtils.validateAndExtractUsername(token)
        );
    }

    @Test
    void shouldRejectMalformedToken() {

        assertThrows(
                MalformedJwtException.class,
                () -> jwtUtils.validateAndExtractUsername(
                        "invalid-token")
        );
    }

    @Test
    void shouldRejectUnsignedToken() {

        // Arrange
        String unsignedToken = Jwts.builder()
                .subject(EMAIL)
                .expiration(Date.from(
                        Instant.now().plusSeconds(3600)))
                .compact();

        // Act & Assert
        assertThrows(
                UnsupportedJwtException.class,
                () -> jwtUtils.validateAndExtractUsername(unsignedToken)
        );
    }

    @Test
    void shouldRejectEmptyToken() {

        assertThrows(
                IllegalArgumentException.class,
                () -> jwtUtils.validateAndExtractUsername("")
        );
    }

    @Test
    void shouldRejectBlankToken() {

        assertThrows(
                IllegalArgumentException.class,
                () -> jwtUtils.validateAndExtractUsername("   ")
        );
    }

    @Test
    void shouldRejectNullToken() {

        assertThrows(
                IllegalArgumentException.class,
                () -> jwtUtils.validateAndExtractUsername(null)
        );
    }

    // ========================================
    // HELPERS
    // ========================================

    private Jws<Claims> parseToken(String token) {

        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token);
    }
}
