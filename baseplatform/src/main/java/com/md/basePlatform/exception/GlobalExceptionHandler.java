package com.md.basePlatform.exception;

import com.md.basePlatform.common.Result;
import org.apache.shiro.authz.UnauthorizedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 全局异常处理器 —— 同时支持 Thymeleaf 页面渲染和 REST API JSON 响应。
 *
 * 使用 @ControllerAdvice（非 @RestControllerAdvice）：
 *   - 需要 JSON 响应的方法加 @ResponseBody（处理 /api/** 路径的异常）
 *   - 不加 @ResponseBody 的方法返回 Thymeleaf 视图名（处理页面路径的异常）
 *
 * 这样既保证 REST API 返回统一的 Result JSON，又不破坏 Thymeleaf 错误页面的渲染。
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    // ==================== REST API 异常处理（返回 JSON） ====================

    /**
     * 业务参数异常（API） —— 如无人机编号重复、记录不存在等。
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseBody
    public Result<Void> handleIllegalArgumentApi(IllegalArgumentException ex) {
        return Result.fail(ex.getMessage());
    }

    /**
     * 权限不足异常（API） —— Shiro 的 subject.checkPermission() 失败时抛出。
     */
    @ExceptionHandler(UnauthorizedException.class)
    @ResponseBody
    public Result<Void> handleUnauthorizedApi() {
        return Result.fail(403, "当前账号没有操作权限");
    }

    /**
     * 兜底异常处理（API） —— 捕获所有未被上述 handler 处理的异常。
     */
    @ExceptionHandler(Exception.class)
    public Object handleAny(Exception ex, Model model, javax.servlet.http.HttpServletRequest request) {
        // 如果是 API 请求，返回 JSON
        String uri = request.getRequestURI();
        if (uri != null && uri.startsWith("/api/")) {
            return Result.fail("系统异常: " + ex.getMessage());
        }
        // 页面请求返回 Thymeleaf 错误视图
        model.addAttribute("errorMessage", "系统异常: " + ex.getMessage());
        return "error";
    }
}
