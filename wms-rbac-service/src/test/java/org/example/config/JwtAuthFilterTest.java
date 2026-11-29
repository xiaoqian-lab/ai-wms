package org.example.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.security.Principal;
import org.example.entity.User;
import org.example.mapper.UserMapper;
import org.example.utils.TokenUtil;
import org.example.vo.LoginUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootTest(
    properties = {
        "token.secret=test-only-signing-key-with-at-least-32-bytes",
      "spring.datasource.url=jdbc:h2:mem:jwt_filter;MODE=MySQL",
      "spring.datasource.driver-class-name=org.h2.Driver",
      "spring.datasource.username=sa",
      "spring.datasource.password=",
      "token.header=Authorization"
    })
@Transactional
@AutoConfigureMockMvc
@Import(JwtAuthFilterTest.ProtectedEndpointConfiguration.class)
class JwtAuthFilterTest {
  @Autowired private MockMvc mockMvc;
  @Autowired private TokenUtil tokenUtil;
  @Autowired private UserMapper userMapper;

  @BeforeEach
  void addActiveUser() {
    User user = new User();
    user.setUserId(1L);
    user.setUserName("warehouse");
    user.setPasswordHash("unused");
    user.setStatus(1);
    userMapper.insert(user);
  }

  @Test
  void authenticatesSignedTokenAndDoesNotLeakIdentityToNextRequest() throws Exception {
    User user = new User();
    user.setUserId(1L);
    user.setUserName("warehouse");
    String token = tokenUtil.createToken(new LoginUser(1L, user));
    mockMvc
        .perform(get("/jwt-filter-test/me").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(content().string("warehouse"));
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    mockMvc
        .perform(get("/jwt-filter-test/me"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value(40102));
  }

  @Test
  void invalidTokenUsesAuthenticationEntryPoint() throws Exception {
    mockMvc
        .perform(get("/jwt-filter-test/me").header("Authorization", "Bearer invalid"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value(40102));
  }

  @Test
  void missingTokenCanAccessPublicEndpoint() throws Exception {
    mockMvc
        .perform(get("/jwt-filter-test/public"))
        .andExpect(status().isOk())
        .andExpect(content().string("public"));
  }

  @TestConfiguration
  static class ProtectedEndpointConfiguration {
    @Bean
    @Order(0)
    SecurityFilterChain testChain(
        HttpSecurity http, JwtAuthFilter filter, JwtAuthEntryPoint entryPoint) throws Exception {
      return http.securityMatcher("/jwt-filter-test/**")
          .csrf(AbstractHttpConfigurer::disable)
          .sessionManagement(
              session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
          .authorizeHttpRequests(
              auth ->
                  auth.requestMatchers("/jwt-filter-test/public")
                      .permitAll()
                      .anyRequest()
                      .authenticated())
          .exceptionHandling(errors -> errors.authenticationEntryPoint(entryPoint))
          .addFilterBefore(filter, UsernamePasswordAuthenticationFilter.class)
          .build();
    }

    @Bean
    ProtectedEndpoint protectedEndpoint() {
      return new ProtectedEndpoint();
    }
  }

  @RestController
  static class ProtectedEndpoint {
    @GetMapping("/jwt-filter-test/me")
    String me(Principal principal) {
      return principal.getName();
    }

    @GetMapping("/jwt-filter-test/public")
    String publicEndpoint() {
      return "public";
    }
  }
}
