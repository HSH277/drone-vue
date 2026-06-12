package com.md.basePlatform.interceptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 请求日志拦截器 —— 打印每次 HTTP 请求的方法、URI、状态码和耗时。
 *
 * 执行时机：在 Controller 方法执行前后分别触发。
 * 注册位置：{@link com.md.basePlatform.config.WebMvcConfig}
 */
@Component
public class RequestLoggingInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingInterceptor.class);

    /** 请求开始时间，存储在 ThreadLocal 中以支持多线程并发 */
    private static final ThreadLocal<Long> START_TIME = new ThreadLocal<>();

    /**
     * Controller 方法执行前 —— 记录请求开始时间和基本信息。
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) {
        START_TIME.set(System.currentTimeMillis());
        log.info("[请求开始] {} {} from {}",
                request.getMethod(),
                request.getRequestURI(),
                request.getRemoteAddr());
        return true;
    }

    /**
     * Controller 方法执行后 —— 打印响应状态码和请求耗时。
     */
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
                           Object handler, ModelAndView modelAndView) {
        long cost = System.currentTimeMillis() - START_TIME.get();
        log.info("[请求结束] {} {} -> {} ({}ms)",
                request.getMethod(),
                request.getRequestURI(),
                response.getStatus(),
                cost);
        START_TIME.remove();
    }
}
