package com.example.lostfound.service.impl;

import com.example.lostfound.mapper.StatisticsMapper;
import com.example.lostfound.service.StatisticsService;
import com.example.lostfound.vo.*;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class StatisticsServiceImpl implements StatisticsService {
    private final StatisticsMapper m;

    public StatisticsServiceImpl(StatisticsMapper m) {
        this.m = m;
    }

    public DashboardSummaryVO dashboard() {
        return m.selectDashboardSummary();
    }

    public List<NameValueVO> itemStatus() {
        return m.countByItemStatus();
    }

    public List<NameValueVO> category() {
        return m.countByCategory();
    }

    public List<MonthlyTrendVO> monthly() {
        return m.countMonthlyPublishTrend();
    }

    public List<UserRankVO> userRank() {
        return m.selectUserPublishRank();
    }

    public ClaimSuccessRateVO claimSuccessRate() {
        return m.selectClaimSuccessRate();
    }

    public List<NameValueVO> expiredByMonth() {
        return m.countExpiredByMonth();
    }

    public List<NameValueVO> recentPending() {
        return m.selectRecentPending();
    }
}
