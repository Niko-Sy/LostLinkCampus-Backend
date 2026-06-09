package com.example.lostfound.vo;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class ItemListVO {
    private Long id;
    private String title;
    private String itemType;
    private String location;
    private LocalDateTime eventTime;
    private String status;
    private LocalDateTime expireTime;
    private Integer viewCount;
    private Integer claimCount;
    private String categoryName;
    private String publisherName;
    private String coverImage;
}
