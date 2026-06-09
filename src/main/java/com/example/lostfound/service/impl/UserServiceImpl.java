package com.example.lostfound.service.impl;

import com.example.lostfound.common.*;
import com.example.lostfound.dto.AdminUserQueryDTO;
import com.example.lostfound.exception.BusinessException;
import com.example.lostfound.mapper.UserMapper;
import com.example.lostfound.service.UserService;
import com.example.lostfound.utils.PasswordUtil;
import com.example.lostfound.vo.UserInfoVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {
    private final UserMapper userMapper;

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public PageResult<UserInfoVO> page(AdminUserQueryDTO dto) {
        return PageResult.of(userMapper.countAdminUserPage(dto), dto.getPageNum(), dto.getPageSize(),
                userMapper.selectAdminUserPage(dto));
    }

    public UserInfoVO detail(Long id) {
        UserInfoVO u = userMapper.selectUserInfo(id);
        if (u == null)
            throw new BusinessException("用户不存在");
        return u;
    }

    @Transactional
    public void enable(Long id) {
        userMapper.updateStatus(id, 1);
    }

    @Transactional
    public void disable(Long id) {
        userMapper.updateStatus(id, 0);
    }

    @Transactional
    public void updateRole(Long id, String role) {
        if (!Constants.ROLE_USER.equals(role) && !Constants.ROLE_ADMIN.equals(role))
            throw new BusinessException("角色不合法");
        userMapper.updateRole(id, role);
    }

    @Transactional
    public void resetPassword(Long id, String p) {
        userMapper.updatePassword(id, PasswordUtil.encode(p));
    }
}
