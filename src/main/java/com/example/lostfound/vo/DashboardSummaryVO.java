package com.example.lostfound.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class DashboardSummaryVO {
    private Long totalItems;
    private Long todayItems;
    private Long pendingItems;
    private Long availableItems;
    private Long claimingItems;
    private Long waitHandoverItems;
    private Long claimedItems;
    private Long expiredItems;
    private Long totalUsers;
    private BigDecimal claimSuccessRate;
}
