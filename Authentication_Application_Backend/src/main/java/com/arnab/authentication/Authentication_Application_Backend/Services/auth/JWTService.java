package com.arnab.authentication.Authentication_Application_Backend.Services.auth;

import com.arnab.authentication.Authentication_Application_Backend.Entities.Role;
import com.arnab.authentication.Authentication_Application_Backend.Entities.User;
import com.arnab.authentication.Authentication_Application_Backend.Utils.StringUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

@Service
@Getter
@Setter
public class JWTService {
    // We have to do many operations in this file. All the operations that are related to JWT should be done here.

    private final SecretKey secretKey;
    private final long accessTokenExpirationTimeInSeconds;
    private final long refreshTokenExpirationTimeInSeconds;
    private final String issuer;

    JWTService(
            @Value("${security.jwt.secret}") String secretKey,
            @Value("${security.jwt.access-token-expiry-time}") long accessTokenExpirationTimeInSeconds,
            @Value("${security.jwt.refresh-token-expiry-time}") long refreshTokenExpirationTimeInSeconds,
            @Value("${security.jwt.issuer}") String issuer
    ) {
        if (StringUtils.isNullOrEmpty(secretKey) || secretKey.length() < 64) {
            throw new IllegalArgumentException("Invalid JWT Secret Key");
        }

        this.secretKey = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpirationTimeInSeconds = accessTokenExpirationTimeInSeconds;
        this.refreshTokenExpirationTimeInSeconds = refreshTokenExpirationTimeInSeconds;
        this.issuer = issuer;
    }

    // Generate toke -> If we are only passing user then we want
    public String generateToke(User user) {
        Instant now = Instant.now();
        List<String> userRoles = user.getRoles() == null ? new ArrayList<>() : user.getRoles().stream().map(Role::getRoleName).toList();

        return Jwts.
                builder()
                .id(UUID.randomUUID().toString())
                .subject(user.getId().toString())
                .issuer(issuer)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(accessTokenExpirationTimeInSeconds)))
                .claims(Map.of(
                        "email", user.getEmail(),
                        "roles", userRoles,
                        "typ", "access"
                ))
                .signWith(secretKey) // It will automatically take the algorithm
                .compact();
    }

    // Refresh Token -> For generating the refresh toke, we will send the JTW token Id as well
    public String generateRefreshToke(User user, String JWTTokenID) {
        Instant now = Instant.now();
        return Jwts
                .builder()
                .id(JWTTokenID)
                .subject(user.getId().toString())
                .issuer(issuer)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(refreshTokenExpirationTimeInSeconds)))
                .claim("typ", "refresh")
                .signWith(secretKey) // It will automatically take the algorithm
                .compact();
    }

    // Parsing the token
    public Jws<Claims> parseRefreshToken(String JWTTokenID) {
        try {
            return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(JWTTokenID);
        } catch (JwtException e) {
            throw new RuntimeException(e);
        }
    }

    // checking if the current JWT code is an access token or not
    public boolean isAccessToken(String token) {
        Claims claims = parseRefreshToken(token).getPayload();
        return "access".equals(claims.get("typ"));
    }

    // checking if the current JWT code is an access token or not
    public boolean isRefreshToken(String token) {
        Claims claims = parseRefreshToken(token).getPayload();
        return "refresh".equals(claims.get("typ"));
    }

    // get user id from token
    public Long getUserIdFromToken(String token) {
        Claims claims = parseRefreshToken(token).getPayload();
        return Long.parseLong(claims.getSubject());
    }

    // Getting id of the token from token
    public String getIdOfToken(String token) {
        Claims claims = parseRefreshToken(token).getPayload();
        return claims.getId();
    }

    public String getEmailFromToken(String token) {
        Claims claims = parseRefreshToken(token).getPayload();
        return (String)claims.get("email");
    }
}
