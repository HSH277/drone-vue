package com.md.basePlatform.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 跨域（CORS）配置Cross-Origin Resource Sharing 跨域资源共享—— 允许 Vue 前端（localhost:5173）访问后端 API。
 *
 * 为什么需要 CORS：
 *   前端运行在 http://localhost:5173，后端运行在 http://localhost:8080，
 *   浏览器同源策略会阻止跨域请求。通过在后端设置 CORS 响应头，
 *   告知浏览器允许来自指定来源的跨域访问。
 *
 * OPTIONS 预检请求的处理由 {@link JwtFilter#isAccessAllowed} 中的 OPTIONS 放行逻辑配合完成。
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")                         // 只对 /api/** 路径启用 CORS
                .allowedOrigins("http://localhost:5173",
                                "http://127.0.0.1:5173")       // 允许的前端来源
                .allowedMethods("GET", "POST", "PUT",
                                "DELETE", "OPTIONS")            // 允许的 HTTP 方法
                .allowedHeaders("*")                            // 允许所有请求头
                .allowCredentials(true);                       // 允许携带 Cookie/Authorization
    }
}
