package org.example.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.example.utils.TokenUtil;
import org.example.vo.LoginUser;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** JWT认证令牌过滤 从请求头中提取 JWT，验证通过后设置当前请求的认证身份。 */
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
  private final TokenUtil tokenUtil;
  private final org.example.mapper.UserMapper userMapper;

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    if (SecurityContextHolder.getContext().getAuthentication() == null) {
      LoginUser loginUser = tokenUtil.getLoginUser(request);
      if (loginUser != null) {
        try {
          tokenUtil.verifyToken(loginUser);
          var user = userMapper.selectById(loginUser.getUserId());
          if (user == null || !Integer.valueOf(1).equals(user.getStatus())) {
            throw new org.springframework.security.authentication.DisabledException("账号不可用");
          }
          // 用户状态实时生效，不依赖签发时的快照。
          loginUser.setUser(user);
          var authentication =
              UsernamePasswordAuthenticationToken.authenticated(
                  loginUser, null, loginUser.getAuthorities());
          authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
          var context = SecurityContextHolder.createEmptyContext();
          context.setAuthentication(authentication);
          SecurityContextHolder.setContext(context);
        } catch (AuthenticationException exception) {
          SecurityContextHolder.clearContext();
        }
      }
    }
    filterChain.doFilter(request, response);
  }
}
