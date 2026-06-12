package com.md.basePlatform.config;

import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.AuthenticationInfo;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.authc.SimpleAuthenticationInfo;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.config.Ini;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.subject.PrincipalCollection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JWT 认证与授权 Realm —— Shiro 的核心组件，同时处理身份认证和权限加载。
 *
 * 认证流程（Authentication）：
 *   JwtFilter 调用 subject.login(jwtToken) → Shiro 找到支持 JwtToken 的 Realm（本类）
 *   → doGetAuthenticationInfo(jwtToken) → 验证 JWT 签名与过期时间 → 返回用户身份
 *
 * 授权流程（Authorization）：
 *   当调用 subject.checkPermission() 或 @RequiresPermissions 时
 *   → Shiro 调用 doGetAuthorizationInfo() → 从 shiro-users.ini 加载角色与权限
 *
 * 用户/角色/权限数据来源：classpath:shiro-users.ini（与原 IniRealm 共享同一份配置）
 */
public class JwtRealm extends AuthorizingRealm {

    private static final Logger log = LoggerFactory.getLogger(JwtRealm.class);

    /** 从 classpath 加载的 Ini 配置，包含 [users] 和 [roles] 两段 */
    private final Ini ini;

    /** JWT 工具，用于 token 验证 */
    private final JwtUtil jwtUtil;

    public JwtRealm(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
        this.ini = new Ini();
        this.ini.loadFromPath("classpath:shiro-users.ini");
        // 告知 Shiro 本 Realm 只处理 JwtToken 类型的认证请求
        setAuthenticationTokenClass(JwtToken.class);
    }

    /**
     * 声明本 Realm 只支持 {@link JwtToken} 类型的令牌。
     * Shiro 在遍历 Realm 列表时会先用此方法过滤。
     */
    @Override
    public boolean supports(AuthenticationToken token) {
        return token instanceof JwtToken;
    }

    /**
     * 身份认证 —— 验证 JWT 签名和过期时间，确认用户存在于 ini 配置中。
     *
     * @param token JwtToken，其 getPrincipal() 返回 JWT 字符串
     * @return 认证信息，包含用户名（principal）和 JWT 字符串（credentials）
     * @throws AuthenticationException 若 JWT 无效、过期或用户不存在
     */
    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken token) throws AuthenticationException {
        String jwt = (String) token.getPrincipal();

        // 第一步：验证 JWT 签名与过期时间
        if (!jwtUtil.validateToken(jwt)) {
            throw new AuthenticationException("JWT 无效或已过期");
        }

        // 第二步：从 JWT 中提取用户名
        String username = jwtUtil.getUsername(jwt);

        // 第三步：确认该用户存在于 ini 配置中
        Ini.Section users = ini.getSection("users");
        if (users == null || !users.containsKey(username)) {
            throw new AuthenticationException("用户不存在: " + username);
        }

        // 返回认证信息：principal=用户名, credentials=JWT, realmName=本 Realm 名称
        return new SimpleAuthenticationInfo(username, jwt, getName());
    }

    /**
     * 授权加载 —— 从 shiro-users.ini 读取当前用户所属角色及对应权限。
     *
     * ini 格式说明：
     *   [users]  admin=admin123,admin  （格式：用户名=密码,角色1,角色2...）
     *   [roles]  admin=drone:view,drone:add  （格式：角色名=权限1,权限2...）
     *
     * @param principals 当前用户的主体信息（即 doGetAuthenticationInfo 返回的 principal = 用户名）
     * @return 包含角色和权限字符串的授权信息
     */
    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principals) {
        String username = (String) principals.getPrimaryPrincipal();
        SimpleAuthorizationInfo info = new SimpleAuthorizationInfo();

        Ini.Section users = ini.getSection("users");
        if (users != null) {
            String roles = users.get(username);
            if (roles != null) {
                // roles 格式: "password,role1,role2"，用逗号分割
                String[] parts = roles.split(",");
                // 从索引 1 开始：跳过第一个元素（密码），后续均为角色名
                for (int i = 1; i < parts.length; i++) {
                    String role = parts[i].trim();
                    info.addRole(role);

                    // 根据角色名查找对应的权限列表
                    Ini.Section rolesSection = ini.getSection("roles");
                    if (rolesSection != null) {
                        String perms = rolesSection.get(role);
                        if (perms != null) {
                            for (String perm : perms.split(",")) {
                                info.addStringPermission(perm.trim());
                            }
                        }
                    }
                }
            }
        }
        return info;
    }
}
