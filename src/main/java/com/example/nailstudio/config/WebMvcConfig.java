package com.example.nailstudio.config;

import com.example.nailstudio.interceptor.LoginInterceptor;
import com.example.nailstudio.interceptor.RoleInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final LoginInterceptor loginInterceptor;
    private final RoleInterceptor roleInterceptor;
    private final String uploadDir;

    public WebMvcConfig(LoginInterceptor loginInterceptor,
                        RoleInterceptor roleInterceptor,
                        @Value("${storage.upload-dir}") String uploadDir) {
        this.loginInterceptor = loginInterceptor;
        this.roleInterceptor = roleInterceptor;
        this.uploadDir = uploadDir;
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
        // 用 URI 形式拼成 file:/... 的形式，Windows 的 D:\ 和 Linux 的 /home 都能用
        String location = Paths.get(uploadDir).toAbsolutePath().normalize().toUri().toString();
        if (!location.endsWith("/")) {
            location += "/";
        }
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(location);
    }
}
