package com.example.lostfound.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class ItemCategory {
    private Long id;
    private String categoryName;
    private String icon;
    private Integer sortOrder;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
