package com.md.basePlatform.controller;

import com.md.basePlatform.common.Result;
import com.md.basePlatform.config.JwtUtil;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.config.Ini;
import org.apache.shiro.subject.Subject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 认证 REST API 控制器 —— 提供登录、登出和当前用户信息查询。
 *
 * 路径前缀：/api/auth
 * 认证方式：直接从 shiro-users.ini 校验密码（无 IniRealm），成功后签发 JWT。
 *
 * 注意：本控制器位于 /api/** 路径下，但 /api/auth/login 在 JwtFilter 中已被放行，
 * 因此前端无需携带 Token 即可调用登录接口。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    /** 从 classpath 加载的 shiro-users.ini 配置 */
    private final Ini ini;

    /** JWT 工具，用于在登录成功后签发 Token */
    private final JwtUtil jwtUtil;

    public AuthApiController(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
        this.ini = new Ini();
        this.ini.loadFromPath("classpath:shiro-users.ini");
    }

    /**
     * 用户登录 —— 验证用户名密码，成功后返回 JWT Token。
     *
     * 请求体格式：{"username":"admin", "password":"admin123"}
     * 响应示例：{"code":200, "data":{"token":"eyJ...", "username":"admin"}}
     *
     * 认证流程：
     *   1. 提取请求体中的 username 和 password
     *   2. 从 shiro-users.ini 的 [users] 段查找用户
     *   3. 比对密码（纯文本，与 ini 配置一致）
     *   4. 认证成功后用 JwtUtil 生成 Token 返回
     *   5. 用户不存在或密码错误返回 401
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");

        // 从 ini 文件的 [users] 段校验用户密码
        Ini.Section users = ini.getSection("users");
        if (users == null || !users.containsKey(username)) {
            return Result.fail(401, "用户名或密码错误");
        }

        // users 段格式：username=password,role1,role2
        // 第一个逗号前是密码，后面是角色列表
        String entry = users.get(username);
        String storedPassword = entry.split(",")[0];

        if (!password.equals(storedPassword)) {
            return Result.fail(401, "用户名或密码错误");
        }

        // 密码校验通过，签发 JWT Token
        String token = jwtUtil.generateToken(username);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token);
        data.put("username", username);
        return Result.ok(data);
    }

    /**
     * 用户登出 —— 清除当前 Subject 的认证状态。
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        SecurityUtils.getSubject().logout();
        return Result.ok(null);
    }

    /**
     * 获取当前登录用户信息 —— 前端用于判断角色和权限，控制 UI 展示。
     *
     * 响应示例：
     *   admin 用户：{"username":"admin", "roles":"admin", "permissions":"all"}
     *   operator 用户：{"username":"operator", "roles":"operator", "permissions":"view,add,edit"}
     */
    @GetMapping("/userinfo")
    public Result<Map<String, Object>> userinfo() {
        Subject subject = SecurityUtils.getSubject();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("username", subject.getPrincipal());
        // 角色判断：admin 角色拥有完整权限
        data.put("roles", subject.hasRole("admin") ? "admin" : "operator");
        // 权限标识：前端据此控制删除按钮的显示/隐藏
        data.put("permissions", subject.isPermitted("drone:delete") ? "all" : "view,add,edit");
        return Result.ok(data);
    }
}
