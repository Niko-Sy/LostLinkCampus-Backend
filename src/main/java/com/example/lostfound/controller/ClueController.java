package com.example.lostfound.controller;

import com.example.lostfound.annotation.OperationLog;
import com.example.lostfound.common.Result;
import com.example.lostfound.dto.ClueSubmitDTO;
import com.example.lostfound.entity.ClueRecord;
import com.example.lostfound.service.ClueService;
import com.example.lostfound.utils.UserContext;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ClueController {
    private final ClueService service;

    public ClueController(ClueService service) {
        this.service = service;
    }

    @GetMapping("/my/clues")
    public Result<List<ClueRecord>> my() {
        return Result.success(service.myClues(UserContext.getUserId()));
    }

    @GetMapping("/items/{itemId}/clues")
    public Result<List<ClueRecord>> item(@PathVariable Long itemId) {
        return Result.success(service.itemClues(itemId, UserContext.getUserId()));
    }

    @OperationLog(module = "失物线索", operation = "提交线索")
    @PostMapping("/items/{itemId}/clues")
    public Result<Long> submit(@PathVariable Long itemId, @Valid @RequestBody ClueSubmitDTO dto) {
        return Result.success(service.submit(itemId, dto, UserContext.getUserId()));
    }

    @OperationLog(module = "失物线索", operation = "采纳线索")
    @PostMapping("/clues/{id}/accept")
    public Result<Void> accept(@PathVariable Long id) {
        service.accept(id, UserContext.getUserId());
        return Result.success();
    }

    @OperationLog(module = "失物线索", operation = "忽略线索")
    @PostMapping("/clues/{id}/ignore")
    public Result<Void> ignore(@PathVariable Long id) {
        service.ignore(id, UserContext.getUserId());
        return Result.success();
    }
}
