package com.example.lostfound.service.impl;

import com.example.lostfound.common.PageResult;
import com.example.lostfound.dto.*;
import com.example.lostfound.entity.*;
import com.example.lostfound.enums.*;
import com.example.lostfound.exception.BusinessException;
import com.example.lostfound.mapper.*;
import com.example.lostfound.service.*;
import com.example.lostfound.utils.UserContext;
import com.example.lostfound.vo.ClaimDetailVO;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClaimServiceImpl implements ClaimService {
    private static final SecureRandom R = new SecureRandom();
    private final ClaimMapper claimMapper;
    private final ClaimEvidenceMapper evidenceMapper;
    private final ItemMapper itemMapper;
    private final HandoverMapper handoverMapper;
    private final UserMapper userMapper;
    private final StatusLogService log;
    private final NoticeService notice;

    public ClaimServiceImpl(ClaimMapper claimMapper, ClaimEvidenceMapper evidenceMapper, ItemMapper itemMapper,
            HandoverMapper handoverMapper, UserMapper userMapper, StatusLogService log, NoticeService notice) {
        this.claimMapper = claimMapper;
        this.evidenceMapper = evidenceMapper;
        this.itemMapper = itemMapper;
        this.handoverMapper = handoverMapper;
        this.userMapper = userMapper;
        this.log = log;
        this.notice = notice;
    }

    @Transactional
    public Long apply(Long itemId, ClaimApplyDTO dto, Long applicantId) {
        LostFoundItem item = reqItem(itemId);
        if (!ItemTypeEnum.FOUND.name().equals(item.getItemType()))
            throw new BusinessException("只有拾物信息可以提交认领申请");
        if (!List.of(ItemStatusEnum.AVAILABLE.name(), ItemStatusEnum.CLAIMING.name()).contains(item.getStatus()))
            throw new BusinessException("当前物品状态不允许认领");
        if (item.getExpireTime().isBefore(LocalDateTime.now()))
            throw new BusinessException("物品已过期，不能认领");
        if (item.getUserId().equals(applicantId))
            throw new BusinessException("不能认领自己发布的物品");
        if (claimMapper.selectByItemAndApplicant(itemId, applicantId) != null)
            throw new BusinessException("不能重复提交认领申请");
        ClaimApplication c = new ClaimApplication();
        c.setItemId(itemId);
        c.setApplicantId(applicantId);
        c.setApplicantPhone(dto.getApplicantPhone());
        c.setClaimDesc(dto.getClaimDesc());
        c.setProofInfo(dto.getProofInfo());
        c.setLostTime(dto.getLostTime());
        c.setLostLocation(dto.getLostLocation());
        c.setFeatureDesc(dto.getFeatureDesc());
        c.setStatus(ClaimStatusEnum.PENDING.name());
        claimMapper.insert(c);
        saveEvidence(c.getId(), dto.getEvidenceUrls());
        if (ItemStatusEnum.AVAILABLE.name().equals(item.getStatus())) {
            itemMapper.updateItemStatusWithCondition(itemId, ItemStatusEnum.AVAILABLE.name(),
                    ItemStatusEnum.CLAIMING.name(), applicantId, "收到认领申请");
            log.record(BizTypeEnum.ITEM.name(), itemId, item.getStatus(), ItemStatusEnum.CLAIMING.name(), applicantId,
                    "收到认领申请");
        }
        itemMapper.increaseClaimCount(itemId);
        log.record(BizTypeEnum.CLAIM.name(), c.getId(), null, ClaimStatusEnum.PENDING.name(), applicantId, "提交认领申请");
        for (Long adminId : userMapper.selectAdminIds())
            notice.send(adminId, "新的认领申请待审核", item.getTitle(), BizTypeEnum.CLAIM.name(), c.getId());
        notice.send(item.getUserId(), "你的拾物收到认领申请", item.getTitle(), BizTypeEnum.CLAIM.name(), c.getId());
        return c.getId();
    }

    public PageResult<ClaimDetailVO> page(ClaimQueryDTO dto) {
        List<ClaimDetailVO> r = claimMapper.selectClaimPage(dto);
        r.forEach(v -> v.setEvidenceUrls(evidenceMapper.selectUrlsByClaimId(v.getId())));
        return PageResult.of(claimMapper.countClaimPage(dto), dto.getPageNum(), dto.getPageSize(), r);
    }

    public ClaimDetailVO detail(Long id, Long userId) {
        ClaimDetailVO d = claimMapper.selectDetailById(id);
        if (d == null)
            throw new BusinessException("认领申请不存在");
        if (!UserContext.isAdmin() && !d.getApplicantId().equals(userId) && !d.getPublisherId().equals(userId))
            throw new BusinessException("无权查看该认领申请");
        d.setEvidenceUrls(evidenceMapper.selectUrlsByClaimId(id));
        return d;
    }

    @Transactional
    public void supplement(Long id, ClaimApplyDTO dto, Long applicantId) {
        ClaimApplication c = reqClaim(id);
        if (claimMapper.supplementClaim(id, applicantId, dto.getProofInfo(), dto.getFeatureDesc()) == 0)
            throw new BusinessException("仅需补充材料的本人申请可补充");
        saveEvidence(id, dto.getEvidenceUrls());
        log.record(BizTypeEnum.CLAIM.name(), id, c.getStatus(), ClaimStatusEnum.PENDING.name(), applicantId, "补充认领证明材料");
        for (Long adminId : userMapper.selectAdminIds())
            notice.send(adminId, "认领申请已补充材料", "请重新审核", BizTypeEnum.CLAIM.name(), id);
    }

    @Transactional
    public void cancel(Long id, Long applicantId) {
        ClaimApplication c = reqClaim(id);
        if (claimMapper.cancelClaim(id, applicantId) == 0)
            throw new BusinessException("当前认领申请不能取消");
        refreshItemClaimingState(c.getItemId(), applicantId, "claim cancelled");
        log.record(BizTypeEnum.CLAIM.name(), id, c.getStatus(), ClaimStatusEnum.CANCELLED.name(), applicantId,
                "申请人取消认领");
    }

    @Transactional
    public void approve(Long id, Long adminId, ClaimReviewDTO dto) {
        ClaimApplication c = reqClaim(id);
        LostFoundItem item = reqItem(c.getItemId());
        if (!ItemStatusEnum.CLAIMING.name().equals(item.getStatus()))
            throw new BusinessException("物品不处于认领审核中");
        if (claimMapper.approveClaim(id, adminId, dto.getRemark()) == 0)
            throw new BusinessException("该认领申请已被处理");
        claimMapper.invalidateOtherClaims(item.getId(), id);
        itemMapper.updateItemStatusWithCondition(item.getId(), ItemStatusEnum.CLAIMING.name(),
                ItemStatusEnum.WAIT_HANDOVER.name(), adminId, "认领审核通过");
        HandoverRecord h = new HandoverRecord();
        h.setItemId(item.getId());
        h.setClaimId(id);
        h.setPublisherId(item.getUserId());
        h.setApplicantId(c.getApplicantId());
        h.setHandoverCode(String.valueOf(100000 + R.nextInt(900000)));
        h.setStatus(HandoverStatusEnum.WAIT_CONFIRM.name());
        handoverMapper.insert(h);
        log.record(BizTypeEnum.CLAIM.name(), id, c.getStatus(), ClaimStatusEnum.APPROVED.name(), adminId, "管理员审核通过");
        log.record(BizTypeEnum.ITEM.name(), item.getId(), item.getStatus(), ItemStatusEnum.WAIT_HANDOVER.name(),
                adminId, "认领审核通过，进入交接");
        notice.send(c.getApplicantId(), "认领申请已通过", "请与发布人预约交接", BizTypeEnum.HANDOVER.name(), h.getId());
        notice.send(item.getUserId(), "认领申请已通过", "请与申请人预约交接", BizTypeEnum.HANDOVER.name(), h.getId());
    }

    @Transactional
    public void reject(Long id, Long adminId, ClaimReviewDTO dto) {
        ClaimApplication c = reqClaim(id);
        if (claimMapper.rejectClaim(id, adminId, dto.getRemark()) == 0)
            throw new BusinessException("该认领申请已被处理");
        refreshItemClaimingState(c.getItemId(), adminId, "claim rejected");
        log.record(BizTypeEnum.CLAIM.name(), id, c.getStatus(), ClaimStatusEnum.REJECTED.name(), adminId,
                dto.getRemark());
        notice.send(c.getApplicantId(), "认领申请未通过", dto.getRemark(), BizTypeEnum.CLAIM.name(), id);
    }

    @Transactional
    public void needMore(Long id, Long adminId, ClaimReviewDTO dto) {
        ClaimApplication c = reqClaim(id);
        if (claimMapper.updateNeedMore(id, adminId, dto.getRemark(), dto.getSupplementDeadline()) == 0)
            throw new BusinessException("仅待审核申请可要求补充材料");
        log.record(BizTypeEnum.CLAIM.name(), id, c.getStatus(), ClaimStatusEnum.NEED_MORE.name(), adminId,
                dto.getRemark());
        notice.send(c.getApplicantId(), "请补充认领证明材料", dto.getRemark(), BizTypeEnum.CLAIM.name(), id);
    }

    private LostFoundItem reqItem(Long id) {
        LostFoundItem i = itemMapper.selectById(id);
        if (i == null)
            throw new BusinessException("物品不存在");
        return i;
    }

    private ClaimApplication reqClaim(Long id) {
        ClaimApplication c = claimMapper.selectById(id);
        if (c == null)
            throw new BusinessException("认领申请不存在");
        return c;
    }

    private void refreshItemClaimingState(Long itemId, Long operatorId, String remark) {
        LostFoundItem item = itemMapper.selectById(itemId);
        if (item == null || !ItemStatusEnum.CLAIMING.name().equals(item.getStatus())) {
            return;
        }
        if (claimMapper.countActiveClaimsByItemId(itemId) == 0) {
            itemMapper.updateStatusIfCurrent(itemId, ItemStatusEnum.CLAIMING.name(), ItemStatusEnum.AVAILABLE.name());
            log.record(BizTypeEnum.ITEM.name(), itemId, ItemStatusEnum.CLAIMING.name(), ItemStatusEnum.AVAILABLE.name(),
                    operatorId, remark);
        }
    }

    private void saveEvidence(Long id, List<String> urls) {
        if (urls == null || urls.isEmpty())
            return;
        List<ClaimEvidence> list = new ArrayList<>();
        for (int i = 0; i < urls.size(); i++) {
            ClaimEvidence e = new ClaimEvidence();
            e.setClaimId(id);
            e.setEvidenceUrl(urls.get(i));
            e.setSortOrder(i);
            list.add(e);
        }
        evidenceMapper.batchInsert(list);
    }
}
