package com.example.lostfound.service;

import com.example.lostfound.common.PageResult;
import com.example.lostfound.dto.AdminUserQueryDTO;
import com.example.lostfound.vo.UserInfoVO;

public interface UserService {
    PageResult<UserInfoVO> page(AdminUserQueryDTO dto);

    UserInfoVO detail(Long id);

    void enable(Long id);

    void disable(Long id);

    void updateRole(Long id, String role);

    void resetPassword(Long id, String newPassword);
}
