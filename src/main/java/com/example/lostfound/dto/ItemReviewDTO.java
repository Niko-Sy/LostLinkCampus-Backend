package com.example.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ItemReviewDTO {
    private String remark;
    @NotBlank(message = "原因不能为空")
    private String reason;
}
