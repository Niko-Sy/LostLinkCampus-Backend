package com.example.lostfound.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ClueSubmitDTO {
    @NotBlank(message = "线索内容不能为空")
    @Size(max = 500, message = "线索内容不能超过500字")
    private String clueContent;
    private String contactInfo;
}
