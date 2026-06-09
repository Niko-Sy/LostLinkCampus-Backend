package com.example.lostfound.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterDTO {
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度应为3-50")
    private String username;
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 50, message = "密码长度应为6-50")
    private String password;
    @NotBlank(message = "昵称不能为空")
    private String nickname;
    private String phone;
    @Email(message = "邮箱格式不正确")
    private String email;
}
