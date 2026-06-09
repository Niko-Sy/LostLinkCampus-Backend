package com.example.lostfound.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class ClueRecord {
    private Long id;
    private Long itemId;
    private Long userId;
    private String clueContent;
    private String contactInfo;
    private String status;
    private LocalDateTime createTime;
}
