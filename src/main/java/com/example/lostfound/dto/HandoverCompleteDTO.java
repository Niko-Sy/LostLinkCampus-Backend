package com.example.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class HandoverCompleteDTO {
    @NotBlank(message = "交接码不能为空")
    private String handoverCode;
}
