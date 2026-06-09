package com.example.lostfound.vo;

import java.util.List;
import lombok.Data;

@Data
public class StatisticsVO {
    private DashboardSummaryVO dashboard;
    private List<NameValueVO> itemStatus;
    private List<NameValueVO> category;
    private List<MonthlyTrendVO> monthlyTrend;
    private List<UserRankVO> userRank;
    private ClaimSuccessRateVO claimSuccessRate;
}
