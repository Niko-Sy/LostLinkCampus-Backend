package com.example.lostfound.dto;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class ClaimReviewDTO {
    private String remark;
    private LocalDateTime supplementDeadline;
}
