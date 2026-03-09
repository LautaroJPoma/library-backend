package com.lautaro.library.security;

import com.lautaro.library.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Service responsible for generating and validating JWT tokens.
 *
 * <p>Handles:
 * <ul>
 *     <li>Token creation</li>
 *     <li>Username extraction</li>
 *     <li>Token signature validation</li>
 * </ul>
 */
@Service
public class JwtService {

    private final SecretKey key;
    private final long expirationMs;

    public JwtService(@Value("${jwt.secret}") String secret, @Value("${jwt.expiration-ms}") long expirationMs) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    /**
     * Generates a signed JWT token for the given user.
     *
     * <p>The token contains:
     * <ul>
     *     <li>Subject (user email)</li>
     *     <li>Issued date</li>
     *     <li>Expiration date</li>
     * </ul>
     *
     * @param user authenticated user
     * @return signed JWT token
     */
    public String generateToken(User user) {

        Date now = new Date();
        Date exp = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .setSubject(user.getEmail())
                .setIssuedAt(now)
                .setExpiration(exp)
                .signWith(key)
                .compact();
    }

    /**
     * Extracts the username (email) from a JWT token.
     *
     * @param token JWT token
     * @return extracted username
     */
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    /**
     * Parses and validates the JWT token signature.
     *
     * @param token JWT token
     * @return {@link Claims} contained in the token
     */
    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}