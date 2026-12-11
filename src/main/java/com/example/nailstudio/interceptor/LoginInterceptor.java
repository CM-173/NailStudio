package com.example.nailstudio.interceptor;

import com.example.nailstudio.common.Result;
import com.example.nailstudio.entity.Staff;
import com.example.nailstudio.mapper.StaffMapper;
import com.example.nailstudio.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final JsonMapper jsonMapper;
    private final StaffMapper staffMapper;

    public LoginInterceptor(JwtUtil jwtUtil, JsonMapper jsonMapper, StaffMapper staffMapper) {
        this.jwtUtil = jwtUtil;
        this.jsonMapper = jsonMapper;
        this.staffMapper = staffMapper;
    }

    private boolean reject(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(jsonMapper.writeValueAsString(Result.unauthorized("未登录或登录已过期")));
        return false;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return reject(response);
        }
        try {
            Claims claims = jwtUtil.parseToken(header.substring(7));
            Integer staffId = Integer.valueOf(claims.getSubject());
            Staff staff = staffMapper.findById(staffId);
            if (staff == null || !Integer.valueOf(1).equals(staff.getStatus())) {
                return reject(response);
            }
            request.setAttribute("staffId", staffId);
            request.setAttribute("role", claims.get("role", String.class));
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return reject(response);
        }
    }

    public JsonMapper getJsonMapper() {
        return jsonMapper;
    }

    public StaffMapper getStaffMapper() {
        return staffMapper;
    }
}