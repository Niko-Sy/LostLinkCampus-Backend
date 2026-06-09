package com.example.lostfound.config;

import com.example.lostfound.interceptor.*;
import com.example.lostfound.utils.FileUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    private final JwtAuthInterceptor jwt;
    private final AdminRoleInterceptor admin;
    private final OperationLogInterceptor log;
    private final FileUtil fileUtil;
    private final String[] origins;

    public WebMvcConfig(JwtAuthInterceptor jwt, AdminRoleInterceptor admin, OperationLogInterceptor log,
            FileUtil fileUtil, @Value("${app.cors.allowed-origins}") String[] origins) {
        this.jwt = jwt;
        this.admin = admin;
        this.log = log;
        this.fileUtil = fileUtil;
        this.origins = origins;
    }

    public void addCorsMappings(CorsRegistry r) {
        r.addMapping("/api/**").allowedOriginPatterns(origins).allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*").allowCredentials(true).maxAge(3600);
    }

    public void addInterceptors(InterceptorRegistry r) {
        r.addInterceptor(jwt).addPathPatterns("/api/**").excludePathPatterns("/api/auth/login", "/api/auth/register",
                "/api/files/static/**");
        r.addInterceptor(admin).addPathPatterns("/api/admin/**");
        r.addInterceptor(log).addPathPatterns("/api/**");
    }

    public void addResourceHandlers(ResourceHandlerRegistry r) {
        r.addResourceHandler("/api/files/static/**")
                .addResourceLocations(fileUtil.getUploadDir().toUri().toString() + "/");
    }
}
