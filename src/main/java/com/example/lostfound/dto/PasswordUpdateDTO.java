package com.example.lostfound.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class PasswordUpdateDTO {
    @NotBlank(message = "原密码不能为空")
    private String oldPassword;
    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 50, message = "新密码长度应为6-50")
    private String newPassword;
}
