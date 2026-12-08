package com.example.nailstudio.util;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;              // ← 标记方法为测试

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;


class JwtUtilTest {

    private final JwtUtil jwtUtil = new JwtUtil("nailStudioLocalDevOnlyKey2026ChangeInProduction");

    @Test
    void 生成token后能解析出相同的ID和角色() {
        String token = jwtUtil.generateToken(1,"boss");
        Claims claims = jwtUtil.parseToken(token);
        assertEquals("1", claims.getSubject());
        assertEquals("boss", claims.get("role", String.class));
    }

    @Test
    void 有效token校验通过() {
        String token = jwtUtil.generateToken(1, "boss");
        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    void 篡改payload后校验失败() {
        String token = jwtUtil.generateToken(1, "employee");
        String[] parts = token.split("\\.");
        // 把 payload 段换成一个"伪造的"
        String fakePayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"sub\":\"1\",\"role\":\"boss\"}".getBytes(StandardCharsets.UTF_8));
        String tampered = parts[0] + "." + fakePayload + "." + parts[2];
        assertFalse(jwtUtil.validateToken(tampered));
    }

    @Test
    void 空token校验失败() {
        assertFalse(jwtUtil.validateToken(null));
        assertFalse(jwtUtil.validateToken(""));
    }
}