package com.project.mingle.Config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.io.Decoders; // Base64 디코딩을 위해 추가
import java.security.Key;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;

@Component
public class JwtTokenProvider {

    // JWT 서명 키와 만료 시간은 .env(→ application.properties)에서 주입받습니다. 코드에 직접 쓰지 마세요.
    // JWT_SECRET: Base64 문자열, 디코딩 후 64바이트(512비트) 이상. 생성: openssl rand -base64 64
    private final Key key;
    private final long expirationMs;

    public JwtTokenProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration-ms:3600000}") long expirationMs) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("JWT_SECRET 이 설정되지 않았습니다. .env 파일을 확인하세요.");
        }
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret.trim()));
        this.expirationMs = expirationMs;
    }

    public String generateToken(String userId) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .setSubject(userId)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key, SignatureAlgorithm.HS512) // Key 객체와 HS512 알고리즘 사용
                .compact();
    }
    /**
     * 주어진 JWT 토큰을 파싱하여 유효성을 검증합니다.
     * @param token 검증할 JWT 토큰
     * @return 토큰이 유효하면 true, 아니면 false
     */
    public boolean validateToken(String token) {
        try {
            Jws<Claims> claims = Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return !claims.getBody().getExpiration().before(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            System.err.println("JWT Token validation error: " + e.getMessage());
            return false;
        }
    }

    /**
     * 유효한 JWT 토큰에서 사용자 ID(Subject)를 추출합니다.
     * @param token 사용자 ID를 추출할 JWT 토큰
     * @return 추출된 사용자 ID
     */
    public String getUserIdFromToken(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody().getSubject();
    }
}
