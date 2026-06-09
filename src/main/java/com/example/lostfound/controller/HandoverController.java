package com.example.lostfound.controller;

import com.example.lostfound.annotation.OperationLog;
import com.example.lostfound.common.*;
import com.example.lostfound.dto.*;
import com.example.lostfound.service.HandoverService;
import com.example.lostfound.utils.UserContext;
import com.example.lostfound.vo.HandoverVO;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class HandoverController {
    private final HandoverService service;

    public HandoverController(HandoverService service) {
        this.service = service;
    }

    @GetMapping("/my/handovers")
    public Result<PageResult<HandoverVO>> my(@ModelAttribute HandoverQueryDTO dto) {
        dto.setUserId(UserContext.getUserId());
        return Result.success(service.page(dto));
    }

    @GetMapping("/handovers/{id}")
    public Result<HandoverVO> detail(@PathVariable Long id) {
        return Result.success(service.detail(id, UserContext.getUserId()));
    }

    @OperationLog(module = "预约交接", operation = "修改预约")
    @PostMapping("/handovers/{id}/appointment/update")
    public Result<Void> appointment(@PathVariable Long id, @Valid @RequestBody HandoverAppointmentDTO dto) {
        service.updateAppointment(id, dto, UserContext.getUserId());
        return Result.success();
    }

    @OperationLog(module = "预约交接", operation = "确认预约")
    @PostMapping("/handovers/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        service.confirm(id, UserContext.getUserId());
        return Result.success();
    }

    @OperationLog(module = "预约交接", operation = "完成交接")
    @PostMapping("/handovers/{id}/complete")
    public Result<Void> complete(@PathVariable Long id, @Valid @RequestBody HandoverCompleteDTO dto) {
        service.complete(id, dto, UserContext.getUserId());
        return Result.success();
    }

    @OperationLog(module = "预约交接", operation = "取消交接")
    @PostMapping("/handovers/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        service.cancel(id, body == null ? null : body.get("remark"), UserContext.getUserId());
        return Result.success();
    }
}
