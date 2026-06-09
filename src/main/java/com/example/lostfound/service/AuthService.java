package com.example.lostfound.service;

import com.example.lostfound.dto.*;
import com.example.lostfound.vo.*;

public interface AuthService {
    Long register(RegisterDTO dto);

    LoginVO login(LoginDTO dto);

    UserInfoVO me(Long userId);

    void updateProfile(Long userId, ProfileUpdateDTO dto);

    void updatePassword(Long userId, PasswordUpdateDTO dto);
}
