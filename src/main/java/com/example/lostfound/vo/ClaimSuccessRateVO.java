package com.example.lostfound.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class ClaimSuccessRateVO {
    private Long totalClaims;
    private Long completedClaims;
    private BigDecimal successRate;
}
