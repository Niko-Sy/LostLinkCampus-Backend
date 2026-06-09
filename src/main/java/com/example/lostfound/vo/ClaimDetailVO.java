package com.example.lostfound.vo;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class ClaimDetailVO {
    private Long id;
    private Long itemId;
    private String itemTitle;
    private Long publisherId;
    private Long applicantId;
    private String applicantName;
    private String applicantPhone;
    private String claimDesc;
    private String proofInfo;
    private LocalDateTime lostTime;
    private String lostLocation;
    private String featureDesc;
    private String status;
    private String reviewRemark;
    private LocalDateTime supplementDeadline;
    private LocalDateTime createTime;
    private List<String> evidenceUrls;
}
