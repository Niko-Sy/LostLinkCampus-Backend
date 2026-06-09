package com.example.lostfound.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class LostFoundItem {
    private Long id;
    private Long userId;
    private Long categoryId;
    private String itemType;
    private String title;
    private String description;
    private String location;
    private LocalDateTime eventTime;
    private String contactInfo;
    private Integer isPublicContact;
    private String status;
    private LocalDateTime expireTime;
    private Integer viewCount;
    private Integer claimCount;
    private Long reviewUserId;
    private LocalDateTime reviewTime;
    private String reviewRemark;
    private LocalDateTime completeTime;
    private String removedReason;
    private Integer version;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
