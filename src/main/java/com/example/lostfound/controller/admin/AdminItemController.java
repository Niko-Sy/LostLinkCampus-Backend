package com.example.lostfound.controller.admin;

import com.example.lostfound.annotation.OperationLog;
import com.example.lostfound.common.PageResult;
import com.example.lostfound.common.Result;
import com.example.lostfound.dto.ItemQueryDTO;
import com.example.lostfound.dto.ItemReviewDTO;
import com.example.lostfound.exception.BusinessException;
import com.example.lostfound.service.ItemService;
import com.example.lostfound.utils.UserContext;
import com.example.lostfound.vo.ItemDetailVO;
import com.example.lostfound.vo.ItemListVO;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/items")
public class AdminItemController {
    private final ItemService service;

    public AdminItemController(ItemService service) {
        this.service = service;
    }

    @GetMapping
    public Result<PageResult<ItemListVO>> page(@ModelAttribute ItemQueryDTO dto) {
        return Result.success(service.page(dto, false));
    }

    @GetMapping("/pending")
    public Result<PageResult<ItemListVO>> pending(@ModelAttribute ItemQueryDTO dto) {
        dto.setStatus("PENDING_REVIEW");
        return Result.success(service.page(dto, false));
    }

    @GetMapping("/{id}")
    public Result<ItemDetailVO> detail(@PathVariable Long id) {
        return Result.success(service.detail(id));
    }

    @GetMapping("/{id}/similar")
    public Result<List<ItemListVO>> similar(@PathVariable Long id) {
        return Result.success(service.similarByItemId(id));
    }

    @OperationLog(module = "物品审核", operation = "审核通过物品")
    @PostMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        service.approve(id, UserContext.getUserId(), body == null ? null : body.get("remark"));
        return Result.success();
    }

    @OperationLog(module = "物品审核", operation = "批量审核通过物品")
    @PostMapping("/batch/approve")
    public Result<Void> batchApprove(@RequestBody Map<String, Object> body) {
        service.batchApprove(parseIds(body), UserContext.getUserId(), text(body, "remark"));
        return Result.success();
    }

    @OperationLog(module = "物品审核", operation = "驳回物品")
    @PostMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Long id, @Valid @RequestBody ItemReviewDTO dto) {
        service.reject(id, UserContext.getUserId(), dto);
        return Result.success();
    }

    @OperationLog(module = "物品管理", operation = "管理员强制下架")
    @PostMapping("/{id}/remove")
    public Result<Void> remove(@PathVariable Long id, @RequestBody Map<String, String> body) {
        service.adminRemove(id, body.get("reason"));
        return Result.success();
    }

    @OperationLog(module = "物品管理", operation = "管理员批量下架")
    @PostMapping("/batch/remove")
    public Result<Void> batchRemove(@RequestBody Map<String, Object> body) {
        service.batchAdminRemove(parseIds(body), text(body, "reason"));
        return Result.success();
    }

    private List<Long> parseIds(Map<String, Object> body) {
        Object raw = body == null ? null : body.get("ids");
        if (!(raw instanceof List<?> list) || list.isEmpty()) {
            throw new BusinessException("请选择物品");
        }
        return list.stream().map(v -> Long.valueOf(String.valueOf(v))).toList();
    }

    private String text(Map<String, Object> body, String key) {
        Object value = body == null ? null : body.get(key);
        return value == null ? null : String.valueOf(value);
    }
}
