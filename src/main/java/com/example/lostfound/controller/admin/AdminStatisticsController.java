package com.example.lostfound.controller.admin;

import com.example.lostfound.common.Result;
import com.example.lostfound.service.StatisticsService;
import com.example.lostfound.vo.ClaimSuccessRateVO;
import com.example.lostfound.vo.MonthlyTrendVO;
import com.example.lostfound.vo.NameValueVO;
import com.example.lostfound.vo.UserRankVO;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/statistics")
public class AdminStatisticsController {
    private final StatisticsService service;

    public AdminStatisticsController(StatisticsService service) {
        this.service = service;
    }

    @GetMapping("/item-status")
    public Result<List<NameValueVO>> itemStatus() {
        return Result.success(service.itemStatus());
    }

    @GetMapping("/category")
    public Result<List<NameValueVO>> category() {
        return Result.success(service.category());
    }

    @GetMapping("/monthly")
    public Result<List<MonthlyTrendVO>> monthly() {
        return Result.success(service.monthly());
    }

    @GetMapping("/user-rank")
    public Result<List<UserRankVO>> userRank() {
        return Result.success(service.userRank());
    }

    @GetMapping("/claim-success-rate")
    public Result<ClaimSuccessRateVO> rate() {
        return Result.success(service.claimSuccessRate());
    }

    @GetMapping("/expire")
    public Result<List<NameValueVO>> expire() {
        return Result.success(service.expiredByMonth());
    }

    @GetMapping("/recent-pending")
    public Result<List<NameValueVO>> recentPending() {
        return Result.success(service.recentPending());
    }
}
