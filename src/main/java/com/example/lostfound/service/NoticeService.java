package com.example.lostfound.service;

import com.example.lostfound.common.PageResult;
import com.example.lostfound.entity.MessageNotice;

public interface NoticeService {
    void send(Long userId, String title, String content, String bizType, Long bizId);

    PageResult<MessageNotice> myNotices(Long userId, Integer pageNum, Integer pageSize);

    long unreadCount(Long userId);

    void markRead(Long id, Long userId);

    void markAllRead(Long userId);

    void delete(Long id, Long userId);
}
