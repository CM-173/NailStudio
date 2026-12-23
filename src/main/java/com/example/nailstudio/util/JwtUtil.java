package com.example.nailstudio.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    /**
     * 密钥，来自 application.properties 的 jwt.secret
     */
    private final String secret;

    public JwtUtil(@Value("${jwt.secret}") String secret) {
        this.secret = secret;
    }

    /**
     * token 有效期：30 天（毫秒）
     */
    private static final long EXPIRATION = 30L * 24 * 60 * 60 * 1000L;

    /**
     * 获取签名密钥
     */
    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成 token
     *
     * @param staffId 员工 ID
     * @param role    角色 boss / employee
     */
    public String generateToken(Integer staffId, String role) {
        return Jwts.builder()
                .subject(String.valueOf(staffId))
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(getKey())
                .compact();
    }

    /**
     * 解析 token，返回 Claims（包含 payload 里的所有内容）
     * 解析失败（签名错、过期）会抛 JwtException
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getKey())      // ← 验签用的密钥
                .build()
                .parseSignedClaims(token)  // ← 解析
                .getPayload();             // ← 拿 Claims（0.12 里叫 getPayload，旧版叫 getBody）
    }

    /**
     * 判断 token 是否有效（不抛异常，返回 false）
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
        return false;
    }
    }
}