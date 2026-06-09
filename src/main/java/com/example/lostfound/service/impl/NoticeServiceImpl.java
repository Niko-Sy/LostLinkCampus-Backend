package com.example.lostfound.service.impl;

import com.example.lostfound.common.PageResult;
import com.example.lostfound.entity.MessageNotice;
import com.example.lostfound.mapper.NoticeMapper;
import com.example.lostfound.service.NoticeService;
import org.springframework.stereotype.Service;

@Service
public class NoticeServiceImpl implements NoticeService {
    private final NoticeMapper mapper;

    public NoticeServiceImpl(NoticeMapper mapper) {
        this.mapper = mapper;
    }

    public void send(Long userId, String title, String content, String bizType, Long bizId) {
        if (userId == null)
            return;
        MessageNotice n = new MessageNotice();
        n.setUserId(userId);
        n.setTitle(title);
        n.setContent(content);
        n.setBizType(bizType);
        n.setBizId(bizId);
        mapper.insert(n);
    }

    public PageResult<MessageNotice> myNotices(Long userId, Integer pageNum, Integer pageSize) {
        int p = pageNum == null || pageNum < 1 ? 1 : pageNum, s = pageSize == null || pageSize < 1 ? 10 : pageSize;
        return PageResult.of(mapper.countByUserId(userId), p, s, mapper.selectByUserId(userId, (p - 1) * s, s));
    }

    public long unreadCount(Long userId) {
        return mapper.countUnread(userId);
    }

    public void markRead(Long id, Long userId) {
        mapper.markRead(id, userId);
    }

    public void markAllRead(Long userId) {
        mapper.markAllRead(userId);
    }

    public void delete(Long id, Long userId) {
        mapper.deleteMine(id, userId);
    }
}
