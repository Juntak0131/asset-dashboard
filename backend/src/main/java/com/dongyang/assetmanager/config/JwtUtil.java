package com.dongyang.assetmanager.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

// JWT 토큰 생성/검증 유틸 — 학교 example2의 JwtUtil과 동일.
@Component
public class JwtUtil {

    @Value("${jwt.secret}")        // application.properties의 jwt.secret 값 주입
    private String secretKey;

    @Value("${jwt.expiration}")    // 토큰 만료 시간(ms) 주입
    private long expirationTime;

    private Key key;

    // @PostConstruct : 스프링이 이 객체를 만들고 의존성(secretKey 등) 주입을 끝낸 "직후"
    //                  딱 한 번 자동으로 실행되는 초기화 메서드. 여기서 서명용 Key를 만듭니다.
    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(secretKey.getBytes());
    }

    // 1. 토큰 생성 — 로그인 성공 시 호출. loginId와 role을 토큰 안에 담습니다.
    public String createToken(String loginId, String role) {
        Claims claims = Jwts.claims();
        claims.put("loginId", loginId);
        claims.put("role", role);

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // 2. 토큰에서 loginId 추출
    public String getLoginId(String token) {
        return parseClaims(token).get("loginId", String.class);
    }

    // 3. 토큰 유효성 검사 (만료/위조 여부)
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
