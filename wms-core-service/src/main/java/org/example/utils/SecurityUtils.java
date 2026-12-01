package org.example.utils;

import jakarta.servlet.http.HttpServletRequest;
import org.example.enums.BaseCode;
import org.example.exception.StockInException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Map;

/** 从认证服务读取当前请求的登录用户。 */
@Component
public class SecurityUtils {
    private final RestClient rbacClient;

    @Autowired
    public SecurityUtils(@Value("${wms.rbac.base-url:http://localhost:8081}") String rbacBaseUrl) {
        this(RestClient.builder(), rbacBaseUrl);
    }

    public SecurityUtils(RestClient.Builder builder, String rbacBaseUrl) {
        this.rbacClient = builder.baseUrl(rbacBaseUrl).build();
    }

    public String getCurrentUsername() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
            throw new StockInException(BaseCode.UNAUTHORIZED);
        }
        HttpServletRequest request = attributes.getRequest();
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.regionMatches(true, 0, "Bearer ", 0, 7)
                || authorization.substring(7).isBlank()) {
            throw new StockInException(BaseCode.UNAUTHORIZED);
        }
        try {
            Map<?, ?> response = rbacClient.get().uri("/api/me")
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .retrieve().body(Map.class);
            if (response != null && response.get("code") instanceof Number code && code.intValue() == 200
                    && response.get("data") instanceof Map<?, ?> data
                    && data.get("username") instanceof String username && !username.isBlank()) {
                return username;
            }
        } catch (RestClientException ex) {
            throw new StockInException(BaseCode.UNAUTHORIZED);
        }
        throw new StockInException(BaseCode.UNAUTHORIZED);
    }
}
