package com.edu.schedule.config;

import com.edu.schedule.common.JwtFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置类
 * 注册JWT拦截器，并配置拦截器排除路径
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private JwtFilter jwtFilter;

    /**
     * 添加拦截器
     * 注册JWT拦截器，排除认证相关路径和Swagger文档路径
     *
     * @param registry 拦截器注册表
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtFilter)
                // 拦截所有路径
                .addPathPatterns("/**")
                // 排除认证相关路径
                .excludePathPatterns("/api/auth/**")
                // 排除Swagger文档相关路径
                .excludePathPatterns(
                        "/doc.html",
                        "/webjars/**",
                        "/swagger-resources/**",
                        "/v3/api-docs/**"
                );
    }
}
