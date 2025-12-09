package com.rentmate.config;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtils {

    // Inject the JWT secret key from the application properties file
    @Value("${jwt.key}")
    private String key;

    //JWT expiration time (in seconds)
    @Value("${jwt.exp-secs}")
    private int exp;

    //Name of the JWT cookie
    @Value("${jwt.cookie-name}")
    private String cookieName;

     // Generates a JWT token containing the  key (example: user's email and phone number) as claims.
    public String generateToken(String key){
            return Jwts.builder()
                    .subject(key)
                    .issuedAt(new Date(System.currentTimeMillis()))
                    .expiration(new Date(System.currentTimeMillis() + exp *  1000L)) // Expires in 1 week
                    .signWith(getKey(), Jwts.SIG.HS256)
                    .compact();
    }    
    
    public SecretKey getKey(){
        return Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8));
    }

    public String getEmail(String token){
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
    // Validates a JWT by verifying its claims and checking whether it has expired
    //TODO:
    public boolean isTokenValid(String token, String email){
        return token != null && getEmail(token).equals(email) && !isTokenExpired(token);
    }

    //Checks if the JWT has expired
    public boolean isTokenExpired(String token){
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getExpiration()
                .before(new Date());
    }

    //Create a HTTP-only cookie containing the JWT
    public ResponseCookie createJwtCookie(String jwt){
        return ResponseCookie.from(cookieName, jwt)
                            .httpOnly(true)
                            .secure(true)
                            .sameSite("Strict")
                            .path("/")
                            .maxAge(exp)
                            .build();
    }

    //Invalidates the JWT cookie by setting its expiration time to 0
    public ResponseCookie invalidateJwtCookie(){
        return ResponseCookie.from(cookieName,"")
                            .httpOnly(true)
                            .secure(true)
                            .sameSite("Strict")
                            .path("/")
                            .maxAge(0)
                            .build();
    }
}
