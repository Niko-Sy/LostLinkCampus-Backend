package com.example.lostfound.controller;

import com.example.lostfound.annotation.OperationLog;
import com.example.lostfound.common.*;
import com.example.lostfound.dto.*;
import com.example.lostfound.service.ClaimService;
import com.example.lostfound.utils.UserContext;
import com.example.lostfound.vo.ClaimDetailVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ClaimController {
    private final ClaimService service;

    public ClaimController(ClaimService service) {
        this.service = service;
    }

    @GetMapping("/my/claims")
    public Result<PageResult<ClaimDetailVO>> my(@ModelAttribute ClaimQueryDTO dto) {
        dto.setApplicantId(UserContext.getUserId());
        return Result.success(service.page(dto));
    }

    @GetMapping("/claims/{id}")
    public Result<ClaimDetailVO> detail(@PathVariable Long id) {
        return Result.success(service.detail(id, UserContext.getUserId()));
    }

    @OperationLog(module = "认领申请", operation = "提交认领申请")
    @PostMapping("/items/{itemId}/claims")
    public Result<Long> apply(@PathVariable Long itemId, @Valid @RequestBody ClaimApplyDTO dto) {
        return Result.success(service.apply(itemId, dto, UserContext.getUserId()));
    }

    @OperationLog(module = "认领申请", operation = "补充认领材料")
    @PostMapping("/claims/{id}/supplement")
    public Result<Void> supplement(@PathVariable Long id, @RequestBody ClaimApplyDTO dto) {
        service.supplement(id, dto, UserContext.getUserId());
        return Result.success();
    }

    @OperationLog(module = "认领申请", operation = "取消认领申请")
    @PostMapping("/claims/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        service.cancel(id, UserContext.getUserId());
        return Result.success();
    }
}
