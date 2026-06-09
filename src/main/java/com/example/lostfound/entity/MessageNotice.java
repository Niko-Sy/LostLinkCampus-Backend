package com.example.lostfound.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class MessageNotice {
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private String bizType;
    private Long bizId;
    private Integer isRead;
    private LocalDateTime readTime;
    private LocalDateTime createTime;
}
