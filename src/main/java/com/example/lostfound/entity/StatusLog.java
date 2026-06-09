package com.example.lostfound.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class StatusLog {
    private Long id;
    private String bizType;
    private Long bizId;
    private String oldStatus;
    private String newStatus;
    private Long operatorId;
    private String remark;
    private LocalDateTime createTime;
}
