package com.example.lostfound.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ProfileUpdateDTO {
    @NotBlank(message = "昵称不能为空")
    private String nickname;
    private String phone;
    @Email(message = "邮箱格式不正确")
    private String email;
    private String avatar;
}
