package com.example.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CategoryDTO {
    @NotBlank(message = "分类名称不能为空")
    private String categoryName;
    private String icon;
    private Integer sortOrder = 0;
}
