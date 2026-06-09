package com.example.lostfound.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class ItemPublishDTO {
    @NotBlank(message = "物品类型不能为空")
    private String itemType;
    @NotNull(message = "分类不能为空")
    private Long categoryId;
    @NotBlank(message = "物品标题不能为空")
    @Size(min = 2, max = 100, message = "标题长度应为2-100")
    private String title;
    @NotBlank(message = "详细描述不能为空")
    @Size(max = 500, message = "描述不能超过500字")
    private String description;
    @NotBlank(message = "地点不能为空")
    private String location;
    @NotNull(message = "发生时间不能为空")
    private LocalDateTime eventTime;
    @NotBlank(message = "联系方式不能为空")
    private String contactInfo;
    private Integer isPublicContact = 0;
    private LocalDateTime expireTime;
    private List<String> imageUrls;
}
