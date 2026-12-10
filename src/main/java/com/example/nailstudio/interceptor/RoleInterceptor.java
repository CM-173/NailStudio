package com.example.nailstudio.interceptor;

import com.example.nailstudio.annotation.RequireRole;
import com.example.nailstudio.common.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;

@Component
public class RoleInterceptor implements HandlerInterceptor {

    private final JsonMapper jsonMapper;

    public RoleInterceptor(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    private boolean reject(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(jsonMapper.writeValueAsString(Result.forbidden("无权访问该接口")));
        return false;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        RequireRole annot = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (annot == null) {
            annot = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }

        if (annot == null) {
            return true;
        }

        Object roleObj = request.getAttribute("role");
        String role = (roleObj instanceof String s) ? s : null;

        for (String allowed : annot.value()) {
            if (allowed.equals(role)) {
                return true;
            }
        }

        return reject(response);
    }
}
