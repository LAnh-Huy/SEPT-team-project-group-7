package com.rentmate.config;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

// This class is the JWT token factory and validator.
// JWT (JSON Web Token) is like a digital passport that proves who the user is without checking the database every time.
//
// How JWT authentication works in our app:
// 1. User logs in with email and password through AuthController
// 2. AuthController calls generateToken() to create a new JWT token with the user's email inside
// 3. The token is stored in an HTTP-only cookie (secure, can't be accessed by JavaScript)
// 4. For every request after that, JwtRequestFilter automatically checks if the token is valid
// 5. We use the email from the token to identify the user without hitting the database constantly
//
// JWT structure (3 parts separated by dots):
// - Header: tells what algorithm we use (HS256)
// - Payload: contains user email and expiration time
// - Signature: proves the token hasn't been tampered with
//
// This class works with:
// - AuthController.java (creates tokens when users log in)
// - JwtRequestFilter.java (validates tokens on every request)
// - SecurityConfig.java (overall security setup)
// - application.properties (stores the secret key and expiration time)
@Component
public class JwtUtils {

    // Secret key used to sign tokens (loaded from application.properties).
    // This is like a master password - keep it secret! If someone gets this, they can create fake tokens.
    @Value("${jwt.key}")
    private String key;

    // How long tokens are valid in seconds (loaded from application.properties).
    // After this time, users need to log in again.
    @Value("${jwt.exp-secs}")
    private int exp;

    // Name of the cookie where we store the JWT token
    @Value("${jwt.cookie-name}")
    private String cookieName;

    // Creates a brand new JWT token containing the user's email.
    // This is called when a user successfully logs in.
    // The token contains:
    // - Subject: user's email (the main identifier)
    // - Issued at: when the token was created
    // - Expiration: when the token will expire
    // - Signature: cryptographic proof that we created this token
    public String generateToken(String email) {
        return Jwts.builder()
                .subject(email) // Store the user's email in the token
                .issuedAt(new Date(System.currentTimeMillis())) // Current time
                .expiration(new Date(System.currentTimeMillis() + exp * 1000L)) // Current time + exp seconds
                .signWith(getKey(), Jwts.SIG.HS256) // Sign with our secret key using HS256 algorithm
                .compact();  // Convert to a string
    }

    // Converts our secret key string into a proper cryptographic key object.
    // This is used for both signing new tokens and verifying existing ones.
    public SecretKey getKey() {
        return Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8));
    }

    // Extracts the user's email from a JWT token.
    // This is used throughout the app to identify who the current user is.
    // The token is parsed, signature is verified, and the email (subject) is returned.
    public String getEmail(String token) {
        return Jwts.parser()
                .verifyWith(getKey()) // Use our secret key to verify signature
                .build()
                .parseSignedClaims(token) // Parse the token
                .getPayload() // Get the data section
                .getSubject();  // Extract the email we stored
    }

    // Checks if a JWT token is valid and belongs to the specified user.
    // A token is valid if:
    // 1. It exists (not null)
    // 2. The email in the token matches the email we're checking
    // 3. The token hasn't expired yet
    public boolean isTokenValid(String token, String email) {
        return token != null && getEmail(token).equals(email) && !isTokenExpired(token);
    }

    // Checks if a JWT token has expired.
    // Returns true if the expiration date in the token is before the current time.
    public boolean isTokenExpired(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getExpiration() // Get the expiration date from token
                .before(new Date());  // Check if it's before now
    }

    // Creates an HTTP-only cookie containing the JWT token.
    // HTTP-only means JavaScript can't access it, which protects against XSS attacks.
    // Secure means it only works over HTTPS in production.
    // SameSite=Strict prevents CSRF attacks.
    public ResponseCookie createJwtCookie(String jwt) {
        return ResponseCookie.from(cookieName, jwt)
                .httpOnly(true) // Can't be accessed by JavaScript
                .secure(true) // Only sent over HTTPS
                .sameSite("Strict") // Don't send to other sites
                .path("/") // Cookie valid for entire site
                .maxAge(exp) // Cookie expires at same time as token
                .build();
    }

    // Creates a cookie that immediately expires, effectively deleting the JWT.
    // This is used when a user logs out.
    public ResponseCookie invalidateJwtCookie() {
        return ResponseCookie.from(cookieName, "")
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("/")
                .maxAge(0) // Expire immediately
                .build();
    }
}
