package com.example.lostfound.controller.admin;
import com.example.lostfound.common.Result; import com.example.lostfound.service.StatisticsService; import com.example.lostfound.vo.DashboardSummaryVO; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/admin/dashboard") public class AdminDashboardController { private final StatisticsService service; public AdminDashboardController(StatisticsService service){this.service=service;} @GetMapping("/summary") public Result<DashboardSummaryVO> summary(){return Result.success(service.dashboard());} }
