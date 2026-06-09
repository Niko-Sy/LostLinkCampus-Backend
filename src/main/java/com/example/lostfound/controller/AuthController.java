package com.example.lostfound.controller;

import com.example.lostfound.common.Result;
import com.example.lostfound.dto.*;
import com.example.lostfound.service.AuthService;
import com.example.lostfound.utils.UserContext;
import com.example.lostfound.vo.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/register")
    public Result<Long> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.success(service.register(dto));
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(service.login(dto));
    }

    @GetMapping("/me")
    public Result<UserInfoVO> me() {
        return Result.success(service.me(UserContext.getUserId()));
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }

    @PostMapping("/profile/update")
    public Result<Void> profile(@Valid @RequestBody ProfileUpdateDTO dto) {
        service.updateProfile(UserContext.getUserId(), dto);
        return Result.success();
    }

    @PostMapping("/password/update")
    public Result<Void> password(@Valid @RequestBody PasswordUpdateDTO dto) {
        service.updatePassword(UserContext.getUserId(), dto);
        return Result.success();
    }
}
