package com.stark.vms.security;

import com.stark.vms.entity.Role;
import com.stark.vms.entity.User;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String TEST_SECRET = "dGVzdC1vbmx5LWp3dC1zZWNyZXQta2V5LWZvci1pc29sYXRlZC1qdW5pdC10ZXN0cw==";

    private JwtService jwtService;
    private User user;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", TEST_SECRET);
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 3_600_000L);

        user = User.builder()
                .id(1L)
                .fullName("Test User")
                .email("user@example.com")
                .password("hashed")
                .role(Role.USER)
                .build();
    }

    @Test
    @DisplayName("Generate token embeds subject and role claim and validates against owner")
    void testGenerateAndValidateToken() {
        String token = jwtService.generateToken(user);

        assertNotNull(token);
        assertEquals("user@example.com", jwtService.extractUsername(token));
        assertEquals("USER", jwtService.extractClaim(token, claims -> claims.get("role", String.class)));
        assertTrue(jwtService.isTokenValid(token, user));
    }

    @Test
    @DisplayName("Token fails validation for a different user")
    void testTokenInvalidForDifferentUser() {
        String token = jwtService.generateToken(user);

        User otherUser = User.builder()
                .id(2L)
                .fullName("Other User")
                .email("other@example.com")
                .password("hashed")
                .role(Role.USER)
                .build();

        assertFalse(jwtService.isTokenValid(token, otherUser));
    }

    @Test
    @DisplayName("Expired token throws ExpiredJwtException")
    void testExpiredTokenThrowsException() {
        SecretKey key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(TEST_SECRET));
        String expiredToken = Jwts.builder()
                .subject(user.getEmail())
                .issuedAt(new Date(System.currentTimeMillis() - 120_000))
                .expiration(new Date(System.currentTimeMillis() - 60_000))
                .signWith(key)
                .compact();

        assertThrows(ExpiredJwtException.class, () -> jwtService.isTokenValid(expiredToken, user));
    }

    @Test
    @DisplayName("Tampered token throws JwtException")
    void testTamperedTokenThrowsException() {
        String token = jwtService.generateToken(user);
        String tampered = token.substring(0, token.length() - 4) + "abcd";

        assertThrows(JwtException.class, () -> jwtService.extractUsername(tampered));
    }
}
