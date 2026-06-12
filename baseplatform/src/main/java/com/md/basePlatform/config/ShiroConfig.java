package com.md.basePlatform.config;

import org.apache.shiro.mgt.SecurityManager;
import org.apache.shiro.spring.security.interceptor.AuthorizationAttributeSourceAdvisor;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.servlet.Filter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Apache Shiro 安全配置 —— 纯 API 模式（前后端分离）。
 *Apache Shiro（读音：shee-roh，日语 “堡垒”），开源轻量级 Java 安全框架，替代笨重的 JAAS，
 无框架依赖、可独立使用、适配 SpringBoot/SpringMVC，主打登录认证、权限授权、会话管理、密码
 加密四大核心能力，常用于后台管理系统、电商权限控制
 * 架构设计：
 *   - 后端仅提供 REST API（/api/**），前端通过 JWT Token 认证
 *   - 不再有 Thymeleaf 页面，所有非 API 路径直接放行（anon）
 *   - 权限控制通过 JwtRealm 加载 shiro-users.ini 中的角色/权限实现
 *
 * 过滤链规则：
 *   /api（应用程序编程接口）/auth/login → anon（登录接口无需认证）
 *   /api/**         → jwt（JWT 认证过滤器）
 *   /**             → anon（其他路径全部放行，后端不提供页面）
 * 
 */
@Configuration
public class ShiroConfig {

    /**
     * JWT 认证 Realm —— 从 shiro-users.ini 加载用户/角色/权限。
     * 替代原 IniRealm，支持 JWT Token 认证而非表单登录。
     */
    @Bean
    public JwtRealm jwtRealm(JwtUtil jwtUtil) {
        return new JwtRealm(jwtUtil);
    }

    /**
     * 核心安全管理器 —— 仅注册 JwtRealm。
     * 不再需要 IniRealm（无表单登录）和 SessionManager（无状态认证）。
     */
    @Bean
    public SecurityManager securityManager(JwtRealm jwtRealm) {
        DefaultWebSecurityManager manager = new DefaultWebSecurityManager();
        manager.setRealms(java.util.Arrays.asList(jwtRealm));
        return manager;
    }

    /**
     * Shiro 过滤器工厂 —— 纯 API 模式，无表单登录重定向。
     *
     * 路径匹配规则（LinkedHashMap 保证插入顺序）：
     * 1. /api/auth/login → anon（登录接口匿名可访问）
     * 2. /api/**         → jwt（JWT 过滤器验证 Bearer Token）
     * 3. /**             → anon（其他路径全部放行，后端不提供页面）
     */
    @Bean
    public ShiroFilterFactoryBean shiroFilterFactoryBean(SecurityManager securityManager, JwtUtil jwtUtil) {
        ShiroFilterFactoryBean bean = new ShiroFilterFactoryBean();
        bean.setSecurityManager(securityManager);
        // 不设置 loginUrl/successUrl/unauthorizedUrl — 纯 API 模式无需重定向

        // 注册自定义 JWT 过滤器
        Map<String, Filter> filters = new LinkedHashMap<>();
        filters.put("jwt", new JwtFilter(jwtUtil));
        bean.setFilters(filters);

        // 过滤链定义
        Map<String, String> filterMap = new LinkedHashMap<>();
        filterMap.put("/api/auth/login", "anon");  // 登录接口匿名访问
        filterMap.put("/api/**", "jwt");            // 其他 API 走 JWT 认证
        filterMap.put("/**", "anon");               // 其余路径全部放行
        bean.setFilterChainDefinitionMap(filterMap);
        return bean;
    }

    /**
     * 开启 Shiro 注解权限检查（@RequiresPermissions 等）。
     * 配合 SecurityUtils.getSubject().checkPermission() 使用。
     */
    @Bean
    public AuthorizationAttributeSourceAdvisor authorizationAttributeSourceAdvisor(SecurityManager securityManager) {
        AuthorizationAttributeSourceAdvisor advisor = new AuthorizationAttributeSourceAdvisor();
        advisor.setSecurityManager(securityManager);
        return advisor;
    }
}
