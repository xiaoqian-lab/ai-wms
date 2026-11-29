package org.example.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.common.ApiResponse;
import org.example.enums.BaseCode;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * JWT 认证入口点处理类
 * 当用户访问受保护接口但是未认证时，返回json格式的错误信息
 */
@Component
@RequiredArgsConstructor
public class JwtAuthEntryPoint implements AuthenticationEntryPoint {
    private final ObjectMapper objectMapper;

    /**
     * 认证入口方法
     * 当用户需要访问认证的接口但是没有认证时，Security会自动调用这个方法
     * @param request HTTP请求对象
     * @param response 响应对象
     * @param authException 认证异常对象
     * @throws IOException IO异常
     */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException {
        if (response.isCommitted()) {
            return;
        }
        response.resetBuffer();

        // 设置HTTP状态码401
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        // 设置字符编码未UTF8
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        // 设置响应内容未JSON
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        response.getWriter().write(objectMapper.writeValueAsString(
                ApiResponse.error(BaseCode.UNAUTHORIZED)));
    }
}
