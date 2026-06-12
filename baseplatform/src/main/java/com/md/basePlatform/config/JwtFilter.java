package com.md.basePlatform.config;

import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.web.filter.authc.BasicHttpAuthenticationFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT 认证过滤器 —— 拦截 /api/** 路径，从请求头 Authorization 中提取 Bearer Token 并完成认证。
 *JWT：JSON 格式令牌，RFC7519 标准，用于前后端分离、微服务登录鉴权
 * 工作原理：
 * 1. 浏览器发起 API 请求时，前端在请求头中携带 "Authorization: Bearer <token>"
 * 2. 该过滤器拦截请求，提取 token 并调用 Shiro 的 subject.login() 完成认证
 * 3. 认证成功则放行，失败则返回 401 JSON 响应
 *
 * 注意：该过滤器注册在 Shiro 的过滤链中（/api/** = jwt），由 ShiroFilter 统一管理，
 * 因此可以安全地使用 getSubject() 访问 SecurityManager。
 */
public class JwtFilter extends BasicHttpAuthenticationFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtFilter.class);

    /** JWT 工具，用于校验 token 有效性 */
    private final JwtUtil jwtUtil;

    public JwtFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    /**
     * 判断是否允许访问 —— Shiro 过滤链的核心方法。
     * 返回 true 表示放行，返回 false 则触发 onAccessDenied()。
     */
    @Override
    protected boolean isAccessAllowed(ServletRequest request, ServletResponse response, Object mappedValue) {
        HttpServletRequest req = (HttpServletRequest) request;

        // 【CORS 支持】OPTIONS 预检请求不携带 Authorization 头，直接放行
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            return true;
        }

        // 【登录接口】登录本身不需要 token，直接放行
        if ("/api/auth/login".equals(req.getRequestURI())) {
            return true;
        }

        // 【JWT 认证】检测请求头中是否有有效 Bearer Token
        if (isLoginAttempt(request, response)) {
            try {
                // 调用 Shiro 完成登录，将当前 Subject 标记为已认证
                executeLogin(request, response);
                return true;
            } catch (Exception e) {
                log.error("JWT 认证失败: {}", e.getMessage());
            }
        }
        return false;
    }

    /**
     * 判断是否为 JWT 登录尝试 —— 检查 Authorization 头是否以 "Bearer " 开头且 token 有效。
     */
    @Override
    protected boolean isLoginAttempt(ServletRequest request, ServletResponse response) {
        HttpServletRequest req = (HttpServletRequest) request;
        String auth = req.getHeader("Authorization");
        return auth != null && auth.startsWith("Bearer ") && jwtUtil.validateToken(auth.substring(7));
    }

    /**
     * 执行 JWT 登录 —— 从请求头提取 token，构造 JwtToken 并交给 Shiro SecurityManager 认证。
     */
    @Override
    protected boolean executeLogin(ServletRequest request, ServletResponse response) {
        HttpServletRequest req = (HttpServletRequest) request;
        String auth = req.getHeader("Authorization");
        String token = auth.substring(7);           // 去掉 "Bearer " 前缀
        getSubject(request, response).login(new JwtToken(token));
        return true;
    }

    /**
     * 认证失败回调 —— 返回标准 JSON 格式的 401 错误，前端据此跳转登录页。
     */
    @Override
    protected boolean onAccessDenied(ServletRequest request, ServletResponse response) throws Exception {
        HttpServletResponse resp = (HttpServletResponse) response;
        resp.setContentType("application/json;charset=UTF-8");
        resp.setStatus(401);
        resp.getWriter().write("{\"code\":401,\"message\":\"请先登录\"}");
        return false;
    }
}
