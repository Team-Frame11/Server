package kr.hs.dgsw.itdaserver.global.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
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

    public String createRefreshToken(Long userId) {
        Instant now = Instant.now();
        Instant expiration = now.plus(refreshTokenExpiration);
        return Jwts.builder()
                .subject(userId.toString())
                .claim("type", "refresh")
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(secretKey)
                .compact();
    }

    private Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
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
}
