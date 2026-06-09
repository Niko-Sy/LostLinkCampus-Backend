package com.example.lostfound.task;

import com.example.lostfound.entity.HandoverRecord;
import com.example.lostfound.enums.*;
import com.example.lostfound.mapper.ClaimMapper;
import com.example.lostfound.mapper.HandoverMapper;
import com.example.lostfound.mapper.ItemMapper;
import com.example.lostfound.service.*;
import java.util.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class HandoverExpireTask {
    private final HandoverMapper mapper;
    private final ClaimMapper claimMapper;
    private final ItemMapper itemMapper;
    private final StatusLogService log;
    private final NoticeService notice;

    public HandoverExpireTask(HandoverMapper mapper, ClaimMapper claimMapper, ItemMapper itemMapper, StatusLogService log,
            NoticeService notice) {
        this.mapper = mapper;
        this.claimMapper = claimMapper;
        this.itemMapper = itemMapper;
        this.log = log;
        this.notice = notice;
    }

    @Scheduled(cron = "0 0 * * * ?")
    @Transactional
    public void expireHandovers() {
        List<HandoverRecord> rs = mapper.selectExpiredHandovers(100);
        if (rs.isEmpty())
            return;
        mapper.batchExpireHandovers(rs.stream().map(HandoverRecord::getId).toList());
        for (HandoverRecord r : rs) {
            claimMapper.rollbackApprovedClaim(r.getClaimId(), ClaimStatusEnum.INVALID.name(), "handover expired");
            itemMapper.updateStatusIfCurrent(r.getItemId(), ItemStatusEnum.WAIT_HANDOVER.name(),
                    ItemStatusEnum.AVAILABLE.name());
            log.record(BizTypeEnum.HANDOVER.name(), r.getId(), r.getStatus(), HandoverStatusEnum.EXPIRED.name(), null,
                    "系统自动标记交接超时");
            log.record(BizTypeEnum.CLAIM.name(), r.getClaimId(), ClaimStatusEnum.APPROVED.name(),
                    ClaimStatusEnum.INVALID.name(), null, "交接超时，认领流程失效");
            log.record(BizTypeEnum.ITEM.name(), r.getItemId(), ItemStatusEnum.WAIT_HANDOVER.name(),
                    ItemStatusEnum.AVAILABLE.name(), null, "交接超时，物品重新开放认领");
            notice.send(r.getPublisherId(), "交接已超时", "请重新协调交接", BizTypeEnum.HANDOVER.name(), r.getId());
            notice.send(r.getApplicantId(), "交接已超时", "请重新协调交接", BizTypeEnum.HANDOVER.name(), r.getId());
        }
    }
}
