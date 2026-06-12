package com.md.basePlatform.controller;

import org.apache.shiro.config.Ini;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 登录页与表单提交，直接从 shiro-users.ini 校验密码。
 */
@Controller
public class AuthController {

    /** 从 classpath 加载的 shiro-users.ini 配置 */
    private final Ini ini;

    public AuthController() {
        this.ini = new Ini();
        this.ini.loadFromPath("classpath:shiro-users.ini");
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/doLogin")
    public String doLogin(@RequestParam("username") String username,
                          @RequestParam("password") String password,
                          Model model) {
        // 从 ini 文件的 [users] 段校验用户密码
        Ini.Section users = ini.getSection("users");
        if (users == null || !users.containsKey(username)) {
            model.addAttribute("error", "用户名或密码错误");
            return "login";
        }

        // users 段格式：username=password,role1,role2
        String entry = users.get(username);
        String storedPassword = entry.split(",")[0];

        if (!password.equals(storedPassword)) {
            model.addAttribute("error", "用户名或密码错误");
            return "login";
        }

        // 密码校验通过，跳转到无人机列表
        return "redirect:/drones";
    }
}
