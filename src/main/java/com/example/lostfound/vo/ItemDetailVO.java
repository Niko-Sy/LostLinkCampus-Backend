package com.example.lostfound.vo;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class ItemDetailVO {
    private Long id;
    private Long userId;
    private Long categoryId;
    private String categoryName;
    private String publisherName;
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
    private String reviewRemark;
    private LocalDateTime createTime;
    private List<String> imageUrls;
}
