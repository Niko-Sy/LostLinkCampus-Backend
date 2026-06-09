package com.example.lostfound.mapper;

import com.example.lostfound.vo.*;
import java.util.*;

public interface StatisticsMapper {
    DashboardSummaryVO selectDashboardSummary();

    List<NameValueVO> countByItemStatus();

    List<NameValueVO> countByCategory();

    List<MonthlyTrendVO> countMonthlyPublishTrend();

    List<UserRankVO> selectUserPublishRank();

    ClaimSuccessRateVO selectClaimSuccessRate();

    List<NameValueVO> countExpiredByMonth();

    List<NameValueVO> selectRecentPending();
}
