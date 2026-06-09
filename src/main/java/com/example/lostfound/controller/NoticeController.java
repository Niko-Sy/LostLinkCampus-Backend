package com.example.lostfound.controller;

import com.example.lostfound.common.*;
import com.example.lostfound.entity.MessageNotice;
import com.example.lostfound.service.NoticeService;
import com.example.lostfound.utils.UserContext;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notices")
public class NoticeController {
    private final NoticeService service;

    public NoticeController(NoticeService service) {
        this.service = service;
    }

    @GetMapping
    public Result<PageResult<MessageNotice>> list(@RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(service.myNotices(UserContext.getUserId(), pageNum, pageSize));
    }

    @GetMapping("/unread-count")
    public Result<Long> unread() {
        return Result.success(service.unreadCount(UserContext.getUserId()));
    }

    @PostMapping("/{id}/read")
    public Result<Void> read(@PathVariable Long id) {
        service.markRead(id, UserContext.getUserId());
        return Result.success();
    }

    @PostMapping("/read-all")
    public Result<Void> readAll() {
        service.markAllRead(UserContext.getUserId());
        return Result.success();
    }

    @PostMapping("/{id}/delete")
    public Result<Void> delete(@PathVariable Long id) {
        service.delete(id, UserContext.getUserId());
        return Result.success();
    }
}
