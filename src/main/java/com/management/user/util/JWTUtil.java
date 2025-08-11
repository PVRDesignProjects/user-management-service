package com.management.user.util;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import javax.crypto.SecretKey;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;

@Component
public class JWTUtil {
	// IMPORTANT: In a real application, retrieve this from an environment variable
	// or secure configuration
	// Do not hardcode a sensitive secret key directly in the code.
	private final String SECRET_KEY = "threater_services_secret_key_that_is_at_least_32_bytes_long";

	 private final SecretKey key; // Change this from Key to SecretKey// Changed to final, initialized in constructor

	public JWTUtil() {
		// Initialize the key once during object creation
		this.key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
	}

	public String generateToken(UserDetails userDetails) {
		// Use TimeUnit for more readable and robust expiration time calculation
		long expirationMillis = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(5); // 1 hour expiration
		Date expirationDate = new Date(expirationMillis);

		return Jwts.builder().subject(userDetails.getUsername()) // email or userId
				.claim("role", userDetails.getAuthorities().iterator().next().getAuthority()).issuedAt(new Date())
				.expiration(expirationDate) // Set expiration using the Date object
				.signWith(key) // Sign with the pre-initialized Key object
				.compact();
	}
	
	 // A helper method to parse the token and extract claims
    private Claims parseClaims(String token) {
    
    	return Jwts.parser()
                .verifyWith(key) // Use the initialized Key for verification
                .build() // Build the parser instance
                .parseSignedClaims(token) // Parse signed claims
                .getPayload(); // Get the claims payload
    }
    
    public String extractUsername(String token) {
        try {
            return parseClaims(token).getSubject();
        } catch (ExpiredJwtException e) {
            // Handle expired token specifically if needed, but for username extraction,
            // we might still want to get the subject even if expired.
            // If you want to strictly only get username from valid tokens, re-throw or return null
            return e.getClaims().getSubject(); // Get subject from expired token
        } catch (Exception e) {
            // Handle other JWT exceptions
            throw new RuntimeException("Error extracting username from token", e);
        }
    }
    
    public boolean validateToken(String token, UserDetails userDetails) {
        try {
            final String username = extractUsername(token); // Extract username first
            Claims claims = parseClaims(token); // Parse claims to check for expiration and validity
            return (username.equals(userDetails.getUsername()) && !claims.getExpiration().before(new Date()));
        } catch (SignatureException | MalformedJwtException | UnsupportedJwtException | IllegalArgumentException e) {
            // Log the exception for debugging
            System.err.println("Invalid JWT signature or format: " + e.getMessage()); //
            return false;
        } catch (ExpiredJwtException e) { // Catch ExpiredJwtException separately
            System.err.println("JWT token is expired: " + e.getMessage()); //
            return false;
        } catch (Exception e) {
            System.err.println("Error validating token: " + e.getMessage());
            return false;
        }
    }
}
