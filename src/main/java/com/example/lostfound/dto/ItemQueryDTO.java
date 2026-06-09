package com.example.lostfound.dto;

import java.time.LocalDateTime;
import lombok.*;

@Data
@EqualsAndHashCode(callSuper = true)
public class ItemQueryDTO extends PageQueryDTO {
    private String itemType;
    private String keyword;
    private Long categoryId;
    private String status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String sortBy;
    private Long userId;
}
