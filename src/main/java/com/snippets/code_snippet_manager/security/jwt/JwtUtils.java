package com.snippets.code_snippet_manager.security.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtils {
    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    @Value("${code.snippet.app.jwtSecret}")
    private String jwtSecret;

    @Value("${code.snippet.app.jwtExpirationMs}")
    private int jwtExpirationMs;

    // Supports both Base64URL-encoded secrets and plain strings (min 32 chars for HMAC-SHA256)
    private SecretKey key() {
        try {
            return Keys.hmacShaKeyFor(Decoders.BASE64URL.decode(jwtSecret));
        } catch (IllegalArgumentException e) {
            return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        }
    }

    // Generate JWT token from user authentication
    public String generateJwtToken(Authentication authentication) {
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();

        return Jwts.builder()
                .subject(userPrincipal.getUsername()) // Use subject() instead of setSubject()
                .issuedAt(new Date())
                .expiration(new Date((new Date()).getTime() + jwtExpirationMs))
                .signWith(key()) // Algorithm is often inferred, or use signWith(key, Algs...)
                .compact();
    }

    // Get username from JWT token
    public String getUserNameFromJwtToken(String token) {
        // Use parser() instead of parserBuilder(), and verifyWith() instead of setSigningKey()
        return Jwts.parser()
                .verifyWith(key())
                .build()
                .parseSignedClaims(token) // parseSignedClaims instead of parseClaimsJws
                .getPayload() // getPayload() instead of getBody()
                .getSubject();
    }

    // Validate JWT token
    public boolean validateJwtToken(String authToken) {
        try {
            Jwts.parser()
                .verifyWith(key())
                .build()
                .parse(authToken);
            return true;
        } catch (MalformedJwtException e) {
            logger.error("Invalid JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            logger.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            logger.error("JWT token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            logger.error("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }
}