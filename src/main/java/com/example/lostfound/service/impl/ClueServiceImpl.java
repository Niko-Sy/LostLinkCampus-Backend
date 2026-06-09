package com.example.lostfound.service.impl;

import com.example.lostfound.dto.ClueSubmitDTO;
import com.example.lostfound.entity.*;
import com.example.lostfound.enums.*;
import com.example.lostfound.exception.BusinessException;
import com.example.lostfound.mapper.*;
import com.example.lostfound.service.*;
import com.example.lostfound.utils.UserContext;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClueServiceImpl implements ClueService {
    private final ClueMapper clueMapper;
    private final ItemMapper itemMapper;
    private final NoticeService notice;
    private final StatusLogService log;

    public ClueServiceImpl(ClueMapper clueMapper, ItemMapper itemMapper, NoticeService notice, StatusLogService log) {
        this.clueMapper = clueMapper;
        this.itemMapper = itemMapper;
        this.notice = notice;
        this.log = log;
    }

    @Transactional
    public Long submit(Long itemId, ClueSubmitDTO dto, Long uid) {
        LostFoundItem item = reqLost(itemId);
        if (item.getUserId().equals(uid))
            throw new BusinessException("不能给自己发布的失物提交线索");
        ClueRecord c = new ClueRecord();
        c.setItemId(itemId);
        c.setUserId(uid);
        c.setClueContent(dto.getClueContent());
        c.setContactInfo(dto.getContactInfo());
        c.setStatus("PENDING");
        clueMapper.insert(c);
        notice.send(item.getUserId(), "收到新的失物线索", dto.getClueContent(), BizTypeEnum.CLUE.name(), c.getId());
        return c.getId();
    }

    public List<ClueRecord> myClues(Long uid) {
        return clueMapper.selectMyClues(uid);
    }

    public List<ClueRecord> itemClues(Long itemId, Long uid) {
        LostFoundItem item = req(itemId);
        if (!UserContext.isAdmin() && !item.getUserId().equals(uid))
            throw new BusinessException("只有发布人或管理员可查看线索");
        return clueMapper.selectByItemId(itemId);
    }

    @Transactional
    public void accept(Long id, Long uid) {
        ClueRecord c = reqClue(id);
        LostFoundItem item = req(c.getItemId());
        if (!UserContext.isAdmin() && !item.getUserId().equals(uid))
            throw new BusinessException("只有发布人或管理员可采纳线索");
        clueMapper.updateStatus(id, "ACCEPTED");
        itemMapper.markFound(item.getId(), item.getUserId());
        log.record(BizTypeEnum.ITEM.name(), item.getId(), item.getStatus(), ItemStatusEnum.CLAIMED.name(), uid,
                "采纳线索并找回");
        notice.send(c.getUserId(), "你的线索已被采纳", item.getTitle(), BizTypeEnum.CLUE.name(), id);
    }

    public void ignore(Long id, Long uid) {
        ClueRecord c = reqClue(id);
        LostFoundItem item = req(c.getItemId());
        if (!UserContext.isAdmin() && !item.getUserId().equals(uid))
            throw new BusinessException("只有发布人或管理员可忽略线索");
        clueMapper.updateStatus(id, "IGNORED");
    }

    private LostFoundItem reqLost(Long id) {
        LostFoundItem item = req(id);
        if (!ItemTypeEnum.LOST.name().equals(item.getItemType())
                || !ItemStatusEnum.AVAILABLE.name().equals(item.getStatus()))
            throw new BusinessException("只有展示中的失物可以提交线索");
        return item;
    }

    private LostFoundItem req(Long id) {
        LostFoundItem item = itemMapper.selectById(id);
        if (item == null)
            throw new BusinessException("物品不存在");
        return item;
    }

    private ClueRecord reqClue(Long id) {
        ClueRecord c = clueMapper.selectById(id);
        if (c == null)
            throw new BusinessException("线索不存在");
        return c;
    }
}
