package com.finausentry.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * ============================================================================
 * FINAUSENTRY AML PLATFORM - JWT SERVICE
 * ============================================================================
 * Purpose:
 * Provides cryptographically secure JSON Web Token generation, decoding,
 * and signature verification using the HMAC-SHA256 algorithm.
 * 
 * In financial compliance applications, stateless JWT tokens ensure:
 * 1. Horizontal scalability across multi-node microservices.
 * 2. Immutable role and identity claims embedded in every request.
 * 3. Strict token expiration (e.g., 24 hours) to limit exposure windows.
 * ============================================================================
 */
@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);

    // Default 256-bit secret key for HMAC-SHA256 (Override via application.properties in production)
    @Value("${finausentry.jwt.secret:FinausentryIntelligentFinancialCrimePlatformSecretKey2026!}")
    private String secretKeyString;

    // Token validity duration in milliseconds: 24 Hours (86,400,000 ms)
    @Value("${finausentry.jwt.expiration-ms:86400000}")
    private long jwtExpirationMs;

    /**
     * Derives a cryptographic HMAC-SHA256 SecretKey from the configured secret string.
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = secretKeyString.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Extracts the Subject (Username) from the token claims.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Generic claim extractor utilizing a functional interface resolver.
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Generates a new JWT token for an authenticated user with default empty extra claims.
     */
    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    /**
     * Generates a signed JWT token containing custom claims, subject, issue date, and expiration.
     *
     * @param extraClaims Additional metadata (e.g. role, email) to encode in payload
     * @param userDetails Spring Security UserDetails containing credentials
     * @return Signed compact JWT string
     */
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .claims(extraClaims)
                .subject(userDetails.getUsername())
                .issuedAt(new Date(now))
                .expiration(new Date(now + jwtExpirationMs))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Validates whether a token matches the supplied UserDetails and has not expired.
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            final String username = extractUsername(token);
            return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
        } catch (JwtException | IllegalArgumentException e) {
            log.error("JWT token validation failure: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Checks if the token's expiration timestamp is before the current system time.
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Extracts the expiration Date from token claims.
     */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Decodes and cryptographically verifies the token signature against our secret key.
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
