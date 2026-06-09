package com.example.lostfound.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class HandoverRecord {
    private Long id;
    private Long itemId;
    private Long claimId;
    private Long publisherId;
    private Long applicantId;
    private LocalDateTime appointTime;
    private String appointLocation;
    private String handoverCode;
    private String status;
    private LocalDateTime completeTime;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
