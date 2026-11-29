package org.example.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class JwtAuthEntryPointTest {
    private final JsonMapper objectMapper = JsonMapper.builder().build();
    private final JwtAuthEntryPoint entryPoint = new JwtAuthEntryPoint(objectMapper);

    @Test
    void returnsUnauthorizedJsonWithoutExceptionDetails() throws Exception {
        var response = new MockHttpServletResponse();
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("partial response");
        entryPoint.commence(new MockHttpServletRequest(), response,
                new InsufficientAuthenticationException("internal token details"));

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentType()).startsWith("application/json");
        assertThat(response.getCharacterEncoding()).isEqualToIgnoringCase(StandardCharsets.UTF_8.name());
        assertThat(response.getHeader("WWW-Authenticate")).isEqualTo("Bearer");
        String body = response.getContentAsString(StandardCharsets.UTF_8);
        var json = objectMapper.readTree(body);
        assertThat(json.get("code").asInt()).isEqualTo(40102);
        assertThat(json.get("message").asText()).isEqualTo("认证失败，请重新登录");
        assertThat(json.get("data").isNull()).isTrue();
        assertThat(body).doesNotContain("internal token details", "partial response");
    }

    @Test
    void leavesCommittedResponseUntouched() throws Exception {
        var response = new MockHttpServletResponse();
        response.setStatus(202);
        response.getWriter().write("already sent");
        response.flushBuffer();
        entryPoint.commence(new MockHttpServletRequest(), response,
                new InsufficientAuthenticationException("unauthenticated"));
        assertThat(response.getStatus()).isEqualTo(202);
        assertThat(response.getContentAsString()).isEqualTo("already sent");
    }
}
