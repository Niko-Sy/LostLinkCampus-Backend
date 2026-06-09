package com.example.lostfound.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class ItemImage {
    private Long id;
    private Long itemId;
    private String imageUrl;
    private Integer sortOrder;
    private LocalDateTime createTime;
}
