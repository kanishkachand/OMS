package com.oms.security.jwt;

import com.oms.config.JwtConfig;
import com.oms.security.UserPrincipal;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

/**
 * JWT token provider for generating and validating access/refresh tokens.
 * <p>
 * Uses HMAC-SHA256 for token signing. Token claims include:
 * <ul>
 *   <li>{@code sub} — user UUID</li>
 *   <li>{@code username} — login username</li>
 *   <li>{@code role} — user's role</li>
 * </ul>
 */
@Slf4j
@Component
public class JwtTokenProvider {

    private final SecretKey signingKey;
    private final long accessTokenExpiryMs;
    private final long refreshTokenExpiryMs;

    public JwtTokenProvider(JwtConfig jwtConfig) {
        byte[] keyBytes = Decoders.BASE64.decode(jwtConfig.getSecret());
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.accessTokenExpiryMs = jwtConfig.getAccessTokenExpiryMs();
        this.refreshTokenExpiryMs = jwtConfig.getRefreshTokenExpiryMs();
    }

    /**
     * Generates an access token for the authenticated user.
     */
    public String generateAccessToken(UserPrincipal userPrincipal) {
        return generateToken(userPrincipal, accessTokenExpiryMs);
    }

    /**
     * Generates a refresh token for the authenticated user.
     */
    public String generateRefreshToken(UserPrincipal userPrincipal) {
        return generateToken(userPrincipal, refreshTokenExpiryMs);
    }

    /**
     * Returns the access token expiry duration in milliseconds.
     */
    public long getAccessTokenExpiryMs() {
        return accessTokenExpiryMs;
    }

    /**
     * Extracts the user UUID from a validated token.
     */
    public UUID getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        return UUID.fromString(claims.getSubject());
    }

    /**
     * Extracts the username from a validated token.
     */
    public String getUsernameFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.get("username", String.class);
    }

    /**
     * Validates the token's signature and expiration.
     *
     * @return true if the token is valid
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("JWT validation failed: {}", e.getMessage());
            return false;
        }
    }

    // ─── Internal ────────────────────────────────────────────────────

    private String generateToken(UserPrincipal userPrincipal, long expiryMs) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiryMs);

        return Jwts.builder()
                .subject(userPrincipal.getId().toString())
                .claim("username", userPrincipal.getUsername())
                .claim("role", userPrincipal.getRole().name())
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    private Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
