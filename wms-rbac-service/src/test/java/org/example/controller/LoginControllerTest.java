package org.example.controller;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.example.entity.User;
import org.example.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "token.secret=test-only-signing-key-with-at-least-32-bytes",
        "spring.datasource.url=jdbc:h2:mem:login_api;MODE=MySQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@AutoConfigureMockMvc
@Transactional
@Sql(scripts = "file:../sql/create_user_table.sql")
class LoginControllerTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private UserMapper userMapper;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private ObjectMapper objectMapper;
    @Value("${token.secret}") private String secret;

    @BeforeEach
    void createUsers() {
        for (String name : new String[]{"warehouse", "disabled"}) {
            User user = new User();
            user.setUserName(name);
            user.setPasswordHash(passwordEncoder.encode("correct-password"));
            user.setStatus(name.equals("disabled") ? 0 : 1);
            userMapper.insert(user);
        }
    }

    @Test
    void returnsSignedTokenWithoutPasswordData() throws Exception {
        String body = mockMvc.perform(post("/api/sessions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"warehouse\",\"password\":\"correct-password\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("ok"))
                .andExpect(jsonPath("$.token").isString())
                .andExpect(jsonPath("$.*").value(org.hamcrest.Matchers.hasSize(3)))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        var data = objectMapper.readTree(body);
        var claims = Jwts.parserBuilder()
                .setSigningKey(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
                .build().parseClaimsJws(data.get("token").asText()).getBody();
        assertThat(claims.getExpiration().getTime()).isGreaterThan(System.currentTimeMillis());
        assertThat(claims.get("user_key", String.class)).contains("warehouse")
                .doesNotContain("password", "$2a$", "correct-password");
    }

    @Test
    void rejectsWrongPasswordMissingUserAndDisabledUser() throws Exception {
        for (String name : new String[]{"warehouse", "missing"}) {
            mockMvc.perform(post("/api/sessions").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\":\"" + name + "\",\"password\":\"wrong\"}"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.code").value(40101));
        }
        mockMvc.perform(post("/api/sessions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"disabled\",\"password\":\"correct-password\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(40301));
    }

    @Test
    void rejectsInvalidRequests() throws Exception {
        for (String body : new String[]{"{}", "null", "{", "{\"username\":\" \"}",
                "{\"username\":\"warehouse\",\"password\":\" \"}"}) {
            mockMvc.perform(post("/api/sessions").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value(40001));
        }
    }
}
