package com.md.basePlatform.config;

import org.apache.shiro.authc.AuthenticationToken;

/**
 * Shiro 认证令牌的 JWT 实现 —— 将 JWT 字符串包装为 Shiro 能识别的 Token 类型。
 *
 * Shiro 的认证流程围绕 AuthenticationToken 接口展开：
 * subject.login(token) → Realm.supports(token) → Realm.doGetAuthenticationInfo(token)
 * 自定义此类型是为了让 JwtRealm 能区分 JWT 认证与传统的用户名密码认证。
 */
public class JwtToken implements AuthenticationToken {

    /** 原始 JWT 字符串 */
    private final String token;

    public JwtToken(String token) {
        this.token = token;
    }

    /**
     * 返回身份主体（Principal）。
     * 在 JWT 场景下，整个 token 字符串即为身份凭证。
     */
    @Override
    public Object getPrincipal() {
        return token;
    }

    /**
     * 返回身份凭证（Credentials）。
     * JWT 本身就是自包含的凭证，因此与 Principal 相同。
     */
    @Override
    public Object getCredentials() {
        return token;
    }
}
