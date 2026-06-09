package com.example.lostfound.controller;

import com.example.lostfound.common.Result;
import com.example.lostfound.service.AuthService;
import com.example.lostfound.utils.UserContext;
import com.example.lostfound.vo.UserInfoVO;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final AuthService service;

    public UserController(AuthService service) {
        this.service = service;
    }

    @GetMapping("/me")
    public Result<UserInfoVO> me() {
        return Result.success(service.me(UserContext.getUserId()));
    }
}
