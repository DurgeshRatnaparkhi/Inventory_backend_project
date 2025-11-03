package com.inventry.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component //  Marks as a Spring Bean
public class JwtTokenProvider {

    @Value("${app.jwt.secret}")
    private String jwtSecret; //  Secret key for signing JWT

    @Value("${app.jwt.expiration-ms}")
    private long jwtExpirationMs; //  Token expiration time in ms

    private Key signingKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8)); //  Convert secret to HMAC key
    }

    public String generateToken(Authentication authentication) {
        UserDetails principal = (UserDetails) authentication.getPrincipal(); //  Get authenticated user details

        //  Extract role from authorities
        String role = principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("ROLE_USER"); //  Default role if none assigned

        Date now = new Date();
        Date expiry = new Date(now.getTime() + jwtExpirationMs); //  Calculate token expiry

        return Jwts.builder()
                .setSubject(principal.getUsername()) //  Set username as subject
                .claim("role", role) //  Add role as claim
                //.claim("name", principal.getUsername())
                .setIssuedAt(now) //  Token issue timestamp
                .setExpiration(expiry) //  Token expiry timestamp
                .signWith(signingKey(), SignatureAlgorithm.HS512) //  Sign token using HS512
                .compact(); //  Build token string
    }

    public String getUsernameFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(signingKey()) //  Set signing key for parsing
                .build()
                .parseClaimsJws(token) //  Parse JWT
                .getBody()
                .getSubject(); //  Extract username (subject)
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(signingKey()) //  Use signing key
                    .build()
                    .parseClaimsJws(token); //  Parse and validate token
            return true; //  Token valid
        } catch (JwtException | IllegalArgumentException ex) {
            return false; //  Invalid or expired token
        }
    }
}
