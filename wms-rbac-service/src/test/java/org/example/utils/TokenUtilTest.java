package org.example.utils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.example.entity.User;
import org.example.vo.LoginUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatCode;

class TokenUtilTest {
    private static final String SECRET = "test-signing-key-for-token-util-at-least-32-bytes";
    private final TokenUtil tokenUtil = new TokenUtil(JsonMapper.builder().build());

    @BeforeEach
    void initialize() {
        ReflectionTestUtils.setField(tokenUtil, "header", "Authorization");
        ReflectionTestUtils.setField(tokenUtil, "secret", SECRET);
        ReflectionTestUtils.setField(tokenUtil, "expireTime", 30);
        tokenUtil.init();
    }

    private MockHttpServletRequest request(String value) {
        var request = new MockHttpServletRequest();
        if (value != null) {
            request.addHeader("Authorization", value);
        }
        return request;
    }

    @Test
    void extractsBearerAndRawTokensFromConfiguredHeader() {
        assertThat(tokenUtil.getToken(request("Bearer abc.def.ghi"))).isEqualTo("abc.def.ghi");
        assertThat(tokenUtil.getToken(request("  bearer   abc.def.ghi  "))).isEqualTo("abc.def.ghi");
        assertThat(tokenUtil.getToken(request("abc.def.ghi"))).isEqualTo("abc.def.ghi");
        for (String value : new String[]{null, "", "  ", "Bearer", "Bearer   "}) {
            assertThat(tokenUtil.getToken(request(value))).isNull();
        }
        ReflectionTestUtils.setField(tokenUtil, "header", "X-Token");
        var request = request("ignored");
        request.addHeader("X-Token", "Bearer custom");
        assertThat(tokenUtil.getToken(request)).isEqualTo("custom");
    }

    @Test
    void restoresIdentityFromTokenCreatedByLogin() {
        User user = new User();
        user.setUserId(1L);
        user.setUserName("warehouse");
        user.setPasswordHash("excluded-password-hash");
        LoginUser original = new LoginUser(1L, user);
        String token = tokenUtil.createToken(original);
        for (String value : new String[]{token, "Bearer " + token}) {
            LoginUser parsed = tokenUtil.getLoginUser(request(value));
            assertThat(parsed).isNotNull();
            assertThat(parsed.getUserId()).isEqualTo(1L);
            assertThat(parsed.getUsername()).isEqualTo("warehouse");
            assertThat(parsed.getPassword()).isNull();
            assertThat(parsed.getLoginTime()).isEqualTo(original.getLoginTime() / 1000 * 1000);
            assertThat(parsed.getExpireTime()).isEqualTo(original.getExpireTime() / 1000 * 1000);
        }
    }

    @Test
    void rejectsInvalidExpiredAndIncompleteTokens() {
        for (String value : new String[]{null, "Bearer", "garbage", "Basic abc"}) {
            assertThat(tokenUtil.getLoginUser(request(value))).isNull();
        }
        String identity = "{\"userId\":1,\"userName\":\"warehouse\"}";
        assertThat(tokenUtil.getLoginUser(request(signed(identity, SECRET, new Date(1))))).isNull();
        Date future = new Date(System.currentTimeMillis() + 60000);
        assertThat(tokenUtil.getLoginUser(request(signed(identity, SECRET + "wrong", future)))).isNull();
        for (String value : new String[]{null, "{", "null", "{}", "{\"userId\":1}"}) {
            assertThat(tokenUtil.getLoginUser(request(signed(value, SECRET, future)))).isNull();
        }
        assertThat(tokenUtil.getLoginUser(request(signed(identity, SECRET, null)))).isNull();
    }

    @Test
    void verifiesParsedIdentityExpiryBeforeAuthentication() {
        assertThatThrownBy(() -> tokenUtil.verifyToken(null)).isInstanceOf(CredentialsExpiredException.class);
        LoginUser user = new LoginUser();
        assertThatThrownBy(() -> tokenUtil.verifyToken(user)).isInstanceOf(CredentialsExpiredException.class);
        user.setExpireTime(1L);
        assertThatThrownBy(() -> tokenUtil.verifyToken(user)).isInstanceOf(CredentialsExpiredException.class);
        user.setExpireTime(System.currentTimeMillis());
        assertThatThrownBy(() -> tokenUtil.verifyToken(user)).isInstanceOf(CredentialsExpiredException.class);
        user.setExpireTime(System.currentTimeMillis() + 60000);
        assertThatCode(() -> tokenUtil.verifyToken(user)).doesNotThrowAnyException();
    }

    private String signed(String identity, String secret, Date expiration) {
        return Jwts.builder().claim("user_key", identity).setExpiration(expiration)
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8))).compact();
    }
}
