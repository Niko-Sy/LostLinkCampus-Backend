package com.example.lostfound.service;

import com.example.lostfound.vo.*;
import java.util.*;

public interface StatisticsService {
    DashboardSummaryVO dashboard();

    List<NameValueVO> itemStatus();

    List<NameValueVO> category();

    List<MonthlyTrendVO> monthly();

    List<UserRankVO> userRank();

    ClaimSuccessRateVO claimSuccessRate();

    List<NameValueVO> expiredByMonth();

    List<NameValueVO> recentPending();
}
