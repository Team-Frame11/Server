package kr.hs.dgsw.itdaserver.global.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import kr.hs.dgsw.itdaserver.domain.auth.exception.InvalidTokenException;
import kr.hs.dgsw.itdaserver.domain.user.entity.UserRole;
import kr.hs.dgsw.itdaserver.global.security.jwt.JwtProperties;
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

    public String createAccessToken(Long userId, UserRole role) {
        Instant now = Instant.now();
        Instant expiration = now.plus(accessTokenExpiration);
        return Jwts.builder()
                .subject(userId.toString())
                .claim("type", "access")
                .claim("role", role.name())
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
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            if (claims.getExpiration() == null || claims.getSubject() == null || claims.getSubject().isBlank()) {
                throw new InvalidTokenException();
            }
            return claims;
        } catch (JwtException | IllegalArgumentException exception) {
            throw new InvalidTokenException();
        }
    }

    public AccessTokenInfo parseAccessToken(String token) {
        Claims claims = parseToken(token);
        if (!"access".equals(claims.get("type"))) {
            throw new InvalidTokenException();
        }
        Object role = claims.get("role");
        return new AccessTokenInfo(userIdFrom(claims), role instanceof String r ? r : null);
    }

    public Long getUserId(String token) {
        return userIdFrom(parseToken(token));
    }

    private Long userIdFrom(Claims claims) {
        String subject = claims.getSubject();
        try {
            Long userId = Long.valueOf(subject);
            if (userId <= 0) {
                throw new InvalidTokenException();
            }
            return userId;
        } catch (NumberFormatException exception) {
            throw new InvalidTokenException();
        }
    }

    public String getTokenType(String token) {
        Claims claims = parseToken(token);
        Object type = claims.get("type");
        if (!(type instanceof String tokenType)) {
            throw new InvalidTokenException();
        }
        return tokenType;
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
        Object id = claims.get("jti");
        if (id == null) return null;
        if (!(id instanceof String tokenId)) throw new InvalidTokenException();
        return tokenId;
    }

    public Instant getExpiration(String token) {
        Claims claims = parseToken(token);
        return claims.getExpiration().toInstant();
    }
}
