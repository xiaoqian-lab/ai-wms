package org.example.service;

import org.example.entity.User;

import org.example.dto.LoginDto;
import org.example.vo.LoginVo;

public interface UserService {

    LoginVo login(LoginDto loginDto);

    public User selectUserByUserName(String userName);
}
