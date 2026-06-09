package com.example.lostfound.task;

import com.example.lostfound.entity.LostFoundItem;
import com.example.lostfound.enums.*;
import com.example.lostfound.mapper.*;
import com.example.lostfound.service.*;
import java.util.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ItemExpireTask {
    private final ItemMapper itemMapper;
    private final ClaimMapper claimMapper;
    private final StatusLogService log;
    private final NoticeService notice;

    public ItemExpireTask(ItemMapper itemMapper, ClaimMapper claimMapper, StatusLogService log, NoticeService notice) {
        this.itemMapper = itemMapper;
        this.claimMapper = claimMapper;
        this.log = log;
        this.notice = notice;
    }

    @Scheduled(cron = "0 */10 * * * ?")
    @Transactional
    public void expireItems() {
        List<LostFoundItem> items = itemMapper.selectExpiredItems(100);
        if (items.isEmpty())
            return;
        List<Long> ids = items.stream().map(LostFoundItem::getId).toList();
        itemMapper.batchExpireItems(ids);
        claimMapper.invalidateClaimsByExpiredItems(ids);
        for (LostFoundItem i : items) {
            log.record(BizTypeEnum.ITEM.name(), i.getId(), i.getStatus(), ItemStatusEnum.EXPIRED.name(), null,
                    "系统自动过期下架");
            notice.send(i.getUserId(), "物品已自动过期下架", i.getTitle(), BizTypeEnum.ITEM.name(), i.getId());
        }
    }
}
