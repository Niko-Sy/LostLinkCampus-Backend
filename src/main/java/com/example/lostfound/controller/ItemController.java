package com.example.lostfound.controller;

import com.example.lostfound.annotation.OperationLog;
import com.example.lostfound.common.*;
import com.example.lostfound.dto.*;
import com.example.lostfound.service.ItemService;
import com.example.lostfound.utils.UserContext;
import com.example.lostfound.vo.*;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ItemController {
    private final ItemService service;

    public ItemController(ItemService service) {
        this.service = service;
    }

    @GetMapping("/items")
    public Result<PageResult<ItemListVO>> page(@ModelAttribute ItemQueryDTO dto) {
        return Result.success(service.page(dto, true));
    }

    @GetMapping("/items/{id}")
    public Result<ItemDetailVO> detail(@PathVariable Long id) {
        return Result.success(service.publicDetail(id));
    }

    @GetMapping("/items/{id}/private-detail")
    public Result<ItemDetailVO> privateDetail(@PathVariable Long id) {
        return Result.success(service.detailForUser(id, UserContext.getUserId()));
    }

    @PostMapping("/items/{id}/view/increase")
    public Result<Void> view(@PathVariable Long id) {
        service.increaseView(id);
        return Result.success();
    }

    @GetMapping("/my/items")
    public Result<PageResult<ItemListVO>> my(@ModelAttribute ItemQueryDTO dto) {
        dto.setUserId(UserContext.getUserId());
        return Result.success(service.page(dto, false));
    }

    @PostMapping("/items/similar")
    public Result<List<ItemListVO>> similar(@Valid @RequestBody ItemPublishDTO dto) {
        return Result.success(service.similar(dto));
    }

    @OperationLog(module = "物品发布", operation = "发布失物或拾物")
    @PostMapping("/items")
    public Result<Long> publish(@Valid @RequestBody ItemPublishDTO dto) {
        return Result.success(service.publish(dto, UserContext.getUserId()));
    }

    @OperationLog(module = "物品管理", operation = "修改本人发布")
    @PostMapping("/items/{id}/update")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ItemPublishDTO dto) {
        service.update(id, dto, UserContext.getUserId());
        return Result.success();
    }

    @OperationLog(module = "物品管理", operation = "发布人下架")
    @PostMapping("/items/{id}/remove")
    public Result<Void> remove(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        service.removeMine(id, UserContext.getUserId(), body == null ? null : body.get("reason"));
        return Result.success();
    }

    @OperationLog(module = "物品管理", operation = "删除本人发布")
    @PostMapping("/items/{id}/delete")
    public Result<Void> delete(@PathVariable Long id) {
        service.deleteMine(id, UserContext.getUserId());
        return Result.success();
    }

    @OperationLog(module = "物品管理", operation = "撤回待审核信息")
    @PostMapping("/items/{id}/withdraw")
    public Result<Void> withdraw(@PathVariable Long id) {
        service.withdraw(id, UserContext.getUserId());
        return Result.success();
    }

    @OperationLog(module = "物品管理", operation = "标记失物找回")
    @PostMapping("/items/{id}/mark-found")
    public Result<Void> mark(@PathVariable Long id) {
        service.markFound(id, UserContext.getUserId());
        return Result.success();
    }
}
