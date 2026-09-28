package kr.hs.dgsw.itdaserver.global.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import kr.hs.dgsw.itdaserver.domain.auth.exception.InvalidTokenException;
import kr.hs.dgsw.itdaserver.global.config.JwtProperties;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;


import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtProvider {
    private final SecretKey secretKey;
    private final Duration accessTokenExpiration;
    private final Duration refreshTokenExpiration;

    JwtProvider(JwtProperties properties) {
        accessTokenExpiration =  properties.accessTokenExpiration();
        refreshTokenExpiration =  properties.refreshTokenExpiration();
        byte[] secretKeyBytes = Decoders.BASE64.decode(properties.secret());
        secretKey = Keys.hmacShaKeyFor(secretKeyBytes);
    }

    public String createAccessToken(Long userId) {
        Instant now = Instant.now();
        Instant expiration = now.plus(accessTokenExpiration);
        return Jwts.builder()
                .subject(userId.toString())
                .claim("type", "access")
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(secretKey)
                .compact();
    }

    public String createRefreshToken(Long userId, String jti) {
        Instant now = Instant.now();
        Instant expiration = now.plus(refreshTokenExpiration);
        return Jwts.builder()
                .id(jti)
                .subject(userId.toString())
                .claim("type", "refresh")
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(secretKey)
                .compact();
    }

    private Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException exception) {
            throw new InvalidTokenException();
        }
    }

    public Long getUserId(String token) {
        Claims claims = parseToken(token);
        String subject = claims.getSubject();
        return Long.valueOf(subject);
    }

    public String getTokenType(String token) {
        Claims claims = parseToken(token);
        return claims.get("type", String.class);
    }

    public void validateRefreshToken(String token) {
        String tokenType = getTokenType(token);
        if (!"refresh".equals(tokenType)) {
            throw new InvalidTokenException();
        }
    }

    public void validateAccessToken(String token) {
        String tokenType = getTokenType(token);
        if (!"access".equals(tokenType)) {
            throw new InvalidTokenException();
        }
    }

    public String getTokenId(String token) {
        Claims claims = parseToken(token);
        return claims.getId();
    }
}