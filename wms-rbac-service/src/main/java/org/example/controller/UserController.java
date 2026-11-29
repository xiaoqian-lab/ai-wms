package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.dto.LoginDto;
import org.example.service.UserService;
import org.example.vo.LoginVo;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class UserController {
  private final UserService userService;

  @PostMapping("/sessions")
  public LoginVo login(@RequestBody LoginDto loginDto) {
    return userService.login(loginDto);
  }
}
