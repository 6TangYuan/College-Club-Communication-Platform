package com.example.common.config;

import com.example.common.interceptor.JwtInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 配置 —— 修仙风格命名"万法归宗"。
 * <p>
 * 注册拦截器链，管理哪些路径需要登录校验。
 * </p>
 *
 * @author 修仙社团 · 阵法院
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;

    public WebMvcConfig(JwtInterceptor jwtInterceptor) {
        this.jwtInterceptor = jwtInterceptor;
    }

    /**
     * 护山大阵部署 —— 注册 JWT 拦截器。
     * <p>
     * 拦截路径策略：
     * <ul>
     *     <li>{@code /api/auth/wx-login} —— 不拦截（未登录也能进）</li>
     *     <li>{@code /api/auth/bind} 及其他 —— 拦截（需要令牌）</li>
     * </ul>
     * </p>
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                // 拦截所有 /api/** 请求
                .addPathPatterns("/api/**")
                // 白名单（免令牌即可访问）：
                .excludePathPatterns(
                        // ---- 认证相关 ----
                        "/api/auth/wx-login",

                        // ---- 宗门大厅（只读） ----
                        "/api/clubs",          // GET  宗门列表
                        "/api/clubs/*",        // GET  宗门详情

                        // ---- 历练布告（只读） ----
                        "/api/activities",     // GET  历练列表
                        "/api/activities/*"  // GET  历练详情
                );
    }
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // 允许所有接口
                .allowedOrigins("http://localhost:5173") // 允许前端 Vue 服务的源地址
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // 允许的请求方法
                .allowedHeaders("*") // 允许的请求头
                .allowCredentials(true) // 是否允许携带 Cookie
                .maxAge(3600); // 预检请求的缓存时间（秒）
    }
}
