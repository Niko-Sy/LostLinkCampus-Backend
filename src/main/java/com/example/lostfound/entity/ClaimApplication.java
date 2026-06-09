package com.example.lostfound.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class ClaimApplication {
    private Long id;
    private Long itemId;
    private Long applicantId;
    private String applicantPhone;
    private String claimDesc;
    private String proofInfo;
    private LocalDateTime lostTime;
    private String lostLocation;
    private String featureDesc;
    private String status;
    private LocalDateTime supplementDeadline;
    private Long reviewUserId;
    private LocalDateTime reviewTime;
    private String reviewRemark;
    private Integer version;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
