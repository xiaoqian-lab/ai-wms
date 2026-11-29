package org.example.utils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.vo.LoginUser;
import org.example.entity.User;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.security.authentication.CredentialsExpiredException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.core.JacksonException;

import java.security.Key;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * token 验证处理
 * JWT令牌的生成、解析、验证
 */
@Component
@RequiredArgsConstructor
public class TokenUtil {

    private final ObjectMapper objectMapper;

    // 令牌自定义标识：HTTP请求头中的携带的token字段名
    @Value("${token.header}")
    private String header;

    @Value("${token.secret}")
    private String secret;

    // 令牌有效期，单位：分钟。
    @Value("${token.expireTime}")
    private int expireTime;

    // JWT签名密钥：将字符串转换成key对象，用于签名
    private Key secretKey;

    @PostConstruct
    public void init() {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 创建令牌
     * 根据用户信息生成 JWT token
     */
    public String createToken(LoginUser loginUser) {
        // 获取当前登录时间戳
        long now = System.currentTimeMillis();

        // 计算过期时间
        long expirationTime = now + TimeUnit.MINUTES.toMillis(expireTime);

        loginUser.setLoginTime(now);
        loginUser.setExpireTime(expirationTime);

        // JWT声明数据
        HashMap<String, Object> claims = new HashMap<>();

        // 仅保存身份信息，避免 UserDetails 的密码属性进入 JWT。
        try {
            claims.put("user_key", objectMapper.writeValueAsString(Map.of(
                    "userId", loginUser.getUserId(), "userName", loginUser.getUsername())));
        } catch (Exception e) {
            throw new RuntimeException("序列化用户信息失败", e);
        }

        // 构建JWT token
        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(expirationTime))
                .signWith(secretKey)
                .compact();

    }

    /**
     * 获取用户身份信息
     * 从HTTP中提取token，解析用户信息
     */
    public LoginUser getLoginUser(HttpServletRequest request) {
        String token = getToken(request);
        if (!StringUtils.hasText(token)) {
            return null;
        }
        try {
            var claims = Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            String identity = claims.get("user_key", String.class);
            Date expiration = claims.getExpiration();
            // JJWT 会校验 exp；这里同时拒绝缺少有效期及到达过期边界的令牌。
            if (!StringUtils.hasText(identity) || expiration == null
                    || expiration.getTime() <= System.currentTimeMillis()) {
                return null;
            }
            User user = objectMapper.readValue(identity, User.class);
            if (user == null || user.getUserId() == null || user.getUserId() <= 0
                    || !StringUtils.hasText(user.getUserName())) {
                return null;
            }
            LoginUser loginUser = new LoginUser(user.getUserId(), user);
            loginUser.setExpireTime(expiration.getTime());
            Date issuedAt = claims.getIssuedAt();
            if (issuedAt != null) {
                loginUser.setLoginTime(issuedAt.getTime());
            }
            return loginUser;
        } catch (JwtException | IllegalArgumentException | JacksonException exception) {
            return null;
        }
    }

    /**
     * 校验已解析身份的有效期；调用前应先通过 getLoginUser 验证 JWT 签名。
     */
    public void verifyToken(LoginUser loginUser) {
        if (loginUser == null || loginUser.getExpireTime() == null
                || loginUser.getExpireTime() <= System.currentTimeMillis()) {
            throw new CredentialsExpiredException("令牌已过期或缺少有效期");
        }
    }

    public String getToken(HttpServletRequest request) {
        String token = request.getHeader(header);
        if (!StringUtils.hasText(token)) {
            return null;
        }
        token = token.trim();
        if (token.regionMatches(true, 0, "Bearer ", 0, 7)) {
            token = token.substring(7).trim();
        } else if (token.equalsIgnoreCase("Bearer")) {
            return null;
        }
        return StringUtils.hasText(token) ? token : null;
    }


}
