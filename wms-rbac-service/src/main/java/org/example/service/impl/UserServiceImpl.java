package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.example.dto.LoginDto;
import org.example.entity.User;
import org.example.enums.BaseCode;
import org.example.exception.UserException;
import org.example.mapper.UserMapper;
import org.example.service.UserService;
import org.example.utils.TokenUtil;
import org.example.vo.LoginUser;
import org.example.vo.LoginVo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final TokenUtil tokenUtil;

    @Override
    public LoginVo login(LoginDto loginDto) {
        if (loginDto == null || loginDto.getUsername() == null || loginDto.getUsername().isBlank()
                || loginDto.getPassword() == null || loginDto.getPassword().isBlank()) {
            throw new UserException(BaseCode.INVALID_ARGUMENT);
        }
        User user = selectUserByUserName(loginDto.getUsername());
        if (user == null || user.getPasswordHash() == null
                || !passwordEncoder.matches(loginDto.getPassword(), user.getPasswordHash())) {
            throw new UserException(BaseCode.INVALID_CREDENTIALS);
        }
        if (!Integer.valueOf(1).equals(user.getStatus())) {
            throw new UserException(BaseCode.USER_DISABLED);
        }
        LoginUser loginUser = new LoginUser(user.getUserId(), user);
        String token = tokenUtil.createToken(loginUser);
        return new LoginVo(BaseCode.SUCCESS, token);
    }


    @Override
    public User selectUserByUserName(String userName) {
        if (userName == null || userName.isBlank()) {
            return null;
        }
        return userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUserName, userName));
    }
}
