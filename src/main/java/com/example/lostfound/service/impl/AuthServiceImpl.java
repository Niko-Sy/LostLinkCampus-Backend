package com.example.lostfound.service.impl;

import com.example.lostfound.common.*;
import com.example.lostfound.dto.*;
import com.example.lostfound.entity.SysUser;
import com.example.lostfound.exception.BusinessException;
import com.example.lostfound.mapper.UserMapper;
import com.example.lostfound.service.AuthService;
import com.example.lostfound.utils.*;
import com.example.lostfound.vo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public Long register(RegisterDTO dto) {
        if (userMapper.selectByUsername(dto.getUsername()) != null)
            throw new BusinessException("用户名已存在");
        if (dto.getPhone() != null && !dto.getPhone().isBlank() && userMapper.selectByPhone(dto.getPhone()) != null)
            throw new BusinessException("手机号已被使用");
        if (dto.getEmail() != null && !dto.getEmail().isBlank() && userMapper.selectByEmail(dto.getEmail()) != null)
            throw new BusinessException("邮箱已被使用");
        SysUser u = new SysUser();
        u.setUsername(dto.getUsername());
        u.setPassword(PasswordUtil.encode(dto.getPassword()));
        u.setNickname(dto.getNickname());
        u.setPhone(dto.getPhone());
        u.setEmail(dto.getEmail());
        u.setRole(Constants.ROLE_USER);
        u.setStatus(1);
        userMapper.insert(u);
        return u.getId();
    }

    @Transactional
    public LoginVO login(LoginDTO dto) {
        SysUser u = userMapper.selectByUsername(dto.getUsername());
        if (u == null || !PasswordUtil.matches(dto.getPassword(), u.getPassword()))
            throw new BusinessException("用户名或密码错误");
        if (u.getStatus() == null || u.getStatus() != 1)
            throw new BusinessException("账号已被禁用");
        userMapper.updateLastLoginTime(u.getId());
        UserInfoVO info = userMapper.selectUserInfo(u.getId());
        return new LoginVO(jwtUtil.generate(new LoginUser(u.getId(), u.getUsername(), u.getNickname(), u.getRole())),
                info);
    }

    public UserInfoVO me(Long userId) {
        return userMapper.selectUserInfo(userId);
    }

    @Transactional
    public void updateProfile(Long userId, ProfileUpdateDTO dto) {
        SysUser u = new SysUser();
        u.setId(userId);
        u.setNickname(dto.getNickname());
        u.setPhone(dto.getPhone());
        u.setEmail(dto.getEmail());
        u.setAvatar(dto.getAvatar());
        userMapper.updateProfile(u);
    }

    @Transactional
    public void updatePassword(Long userId, PasswordUpdateDTO dto) {
        SysUser u = userMapper.selectById(userId);
        if (u == null || !PasswordUtil.matches(dto.getOldPassword(), u.getPassword()))
            throw new BusinessException("原密码错误");
        userMapper.updatePassword(userId, PasswordUtil.encode(dto.getNewPassword()));
    }
}
