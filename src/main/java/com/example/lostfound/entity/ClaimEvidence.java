package com.example.lostfound.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class ClaimEvidence {
    private Long id;
    private Long claimId;
    private String evidenceUrl;
    private Integer sortOrder;
    private LocalDateTime createTime;
}
