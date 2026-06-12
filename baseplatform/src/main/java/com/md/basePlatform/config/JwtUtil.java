package com.md.basePlatform.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * JWT 工具类 —— 负责 Token 的签发、解析与校验。
 *
 * 密钥和过期时间从配置文件注入，支持默认值。
 * 使用 HS256 对称签名算法，适用于单服务架构。
 */
@Component
public class JwtUtil {

    /** JWT 签名密钥，通过 application.yml 中的 jwt.secret 配置 */
    @Value("${jwt.secret:basePlatform-secret-key-2025}")
    private String secret;

    /** Token 过期时间（毫秒），默认 86400000（24小时） */
    @Value("${jwt.expiration:86400000}")
    private long expiration;

    /**
     * 为指定用户名生成 JWT Token。
     *
     * @param username 登录用户名，存入 Token 的 subject 字段
     * @return 签发的 JWT 字符串
     */
    public String generateToken(String username) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expiration);
        return Jwts.builder()
                .setSubject(username)          // 将用户名写入 subject
                .setIssuedAt(now)               // 签发时间
                .setExpiration(expiry)          // 过期时间
                .signWith(SignatureAlgorithm.HS256, secret) // HMAC-SHA256 签名
                .compact();
    }

    /**
     * 从 Token 中提取用户名（subject）。
     *
     * @param token JWT 字符串
     * @return 签发时存入的用户名
     */
    public String getUsername(String token) {
        return getClaims(token).getSubject();
    }

    /**
     * 校验 Token 是否有效（签名正确且未过期）。
     *
     * @param token JWT 字符串
     * @return true=有效, false=无效或已过期
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = getClaims(token);
            // 检查过期时间是否在当前时间之前
            return !claims.getExpiration().before(new Date());
        } catch (Exception e) {
            // 签名错误、格式错误、已过期均视为无效
            return false;
        }
    }

    /**
     * 解析 JWT 并返回其中的 Claims（载荷数据）。
     * 若签名不匹配或 Token 格式错误，会抛出异常。
     */
    private Claims getClaims(String token) {
        return Jwts.parser()
                .setSigningKey(secret)          // 指定验证签名用的密钥
                .parseClaimsJws(token)          // 解析 Token
                .getBody();
    }
}
