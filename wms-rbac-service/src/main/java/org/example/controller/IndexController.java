package org.example.controller;

import org.example.common.ApiResponse;
import org.example.enums.BaseCode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class IndexController {

    @GetMapping("/")
    public ApiResponse<Void> home() {
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(), BaseCode.SUCCESS.getMsg(), null);
    }
}
