package com.example.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RoleUpdateDTO {
    @NotBlank(message = "角色不能为空")
    private String role;
}
