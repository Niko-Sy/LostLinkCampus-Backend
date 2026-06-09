package com.example.lostfound.mapper;

import com.example.lostfound.dto.AdminUserQueryDTO;
import com.example.lostfound.entity.SysUser;
import com.example.lostfound.vo.UserInfoVO;
import java.util.*;
import org.apache.ibatis.annotations.Param;

public interface UserMapper {
    int insert(SysUser user);

    SysUser selectById(@Param("id") Long id);

    SysUser selectByUsername(@Param("username") String username);

    SysUser selectByPhone(@Param("phone") String phone);

    SysUser selectByEmail(@Param("email") String email);

    UserInfoVO selectUserInfo(@Param("id") Long id);

    List<Long> selectAdminIds();

    int updateLastLoginTime(@Param("id") Long id);

    int updateProfile(SysUser user);

    int updatePassword(@Param("id") Long id, @Param("password") String password);

    List<UserInfoVO> selectAdminUserPage(AdminUserQueryDTO dto);

    long countAdminUserPage(AdminUserQueryDTO dto);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int updateRole(@Param("id") Long id, @Param("role") String role);
}
