package com.example.lostfound.controller.admin;

import com.example.lostfound.common.PageResult;
import com.example.lostfound.common.Result;
import com.example.lostfound.dto.HandoverCompleteDTO;
import com.example.lostfound.dto.HandoverQueryDTO;
import com.example.lostfound.service.HandoverService;
import com.example.lostfound.utils.UserContext;
import com.example.lostfound.vo.HandoverVO;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/handovers")
public class AdminHandoverController {
    private final HandoverService service;

    public AdminHandoverController(HandoverService service) {
        this.service = service;
    }

    @GetMapping
    public Result<PageResult<HandoverVO>> page(@ModelAttribute HandoverQueryDTO dto) {
        return Result.success(service.page(dto));
    }

    @GetMapping("/{id}")
    public Result<HandoverVO> detail(@PathVariable Long id) {
        return Result.success(service.detail(id, UserContext.getUserId()));
    }

    @PostMapping("/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        service.confirm(id, UserContext.getUserId());
        return Result.success();
    }

    @PostMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id, @RequestBody HandoverCompleteDTO dto) {
        service.complete(id, dto, UserContext.getUserId());
        return Result.success();
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        service.cancel(id, body == null ? null : body.get("remark"), UserContext.getUserId());
        return Result.success();
    }

    @PostMapping("/{id}/remark/update")
    public Result<Void> updateRemark(@PathVariable Long id, @RequestBody Map<String, String> body) {
        service.updateRemark(id, body.get("remark"));
        return Result.success();
    }
}
