package com.example.nailstudio.config;

import com.example.nailstudio.interceptor.LoginInterceptor;
import com.example.nailstudio.interceptor.RoleInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final LoginInterceptor loginInterceptor;
    private final RoleInterceptor roleInterceptor;

    public WebMvcConfig(LoginInterceptor loginInterceptor, RoleInterceptor roleInterceptor) {
        this.loginInterceptor = loginInterceptor;
        this.roleInterceptor = roleInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor).order(1)
                .addPathPatterns("/**")
                .excludePathPatterns("/auth/login", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/error", "/uploads/**");
        registry.addInterceptor(roleInterceptor).order(2)
                .addPathPatterns("/**")
                .excludePathPatterns("/auth/login", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/error", "/uploads/**");
    }

    /**
     * 静态资源映射：把 /uploads/** 映射到本地上传目录
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:D:/java/NailStudio/uploads/");
    }
}
