package com.example.lostfound.vo;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class HandoverVO {
    private Long id;
    private Long itemId;
    private Long claimId;
    private String itemTitle;
    private Long publisherId;
    private String publisherName;
    private Long applicantId;
    private String applicantName;
    private LocalDateTime appointTime;
    private String appointLocation;
    private String handoverCode;
    private String status;
    private LocalDateTime completeTime;
    private String remark;
    private LocalDateTime createTime;
}
