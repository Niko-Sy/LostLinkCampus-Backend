package com.example.lostfound.service.impl;

import com.example.lostfound.common.PageResult;
import com.example.lostfound.dto.*;
import com.example.lostfound.entity.HandoverRecord;
import com.example.lostfound.enums.*;
import com.example.lostfound.exception.BusinessException;
import com.example.lostfound.mapper.*;
import com.example.lostfound.service.*;
import com.example.lostfound.utils.UserContext;
import com.example.lostfound.vo.HandoverVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HandoverServiceImpl implements HandoverService {
    private final HandoverMapper handoverMapper;
    private final ClaimMapper claimMapper;
    private final ItemMapper itemMapper;
    private final StatusLogService log;
    private final NoticeService notice;

    public HandoverServiceImpl(HandoverMapper handoverMapper, ClaimMapper claimMapper, ItemMapper itemMapper,
            StatusLogService log, NoticeService notice) {
        this.handoverMapper = handoverMapper;
        this.claimMapper = claimMapper;
        this.itemMapper = itemMapper;
        this.log = log;
        this.notice = notice;
    }

    public PageResult<HandoverVO> page(HandoverQueryDTO dto) {
        return PageResult.of(handoverMapper.countHandoverPage(dto), dto.getPageNum(), dto.getPageSize(),
                handoverMapper.selectHandoverPage(dto));
    }

    public HandoverVO detail(Long id, Long uid) {
        HandoverVO d = handoverMapper.selectDetailById(id);
        if (d == null)
            throw new BusinessException("交接记录不存在");
        if (!UserContext.isAdmin() && !d.getPublisherId().equals(uid) && !d.getApplicantId().equals(uid))
            throw new BusinessException("无权查看该交接记录");
        return d;
    }

    @Transactional
    public void updateAppointment(Long id, HandoverAppointmentDTO dto, Long uid) {
        HandoverRecord r = req(id);
        assertP(r, uid);
        if (handoverMapper.updateAppointment(id, dto.getAppointTime(), dto.getAppointLocation()) == 0)
            throw new BusinessException("当前状态不允许修改预约");
        log.record(BizTypeEnum.HANDOVER.name(), id, r.getStatus(), HandoverStatusEnum.WAIT_CONFIRM.name(), uid,
                "修改预约信息");
        both(r, "交接预约已更新", "请确认新的交接时间和地点", id);
    }

    @Transactional
    public void confirm(Long id, Long uid) {
        HandoverRecord r = req(id);
        assertP(r, uid);
        if (handoverMapper.confirmAppointment(id) == 0)
            throw new BusinessException("请先填写预约时间和地点，或记录状态不允许确认");
        log.record(BizTypeEnum.HANDOVER.name(), id, r.getStatus(), HandoverStatusEnum.APPOINTED.name(), uid, "确认交接预约");
        both(r, "交接预约已确认", "请按预约完成交接", id);
    }

    @Transactional
    public void complete(Long id, HandoverCompleteDTO dto, Long uid) {
        HandoverRecord r = req(id);
        assertP(r, uid);
        if (!r.getHandoverCode().equals(dto.getHandoverCode()))
            throw new BusinessException("交接码错误");
        if (handoverMapper.completeHandover(id) == 0)
            throw new BusinessException("仅已预约交接可以完成");
        claimMapper.completeClaim(r.getClaimId());
        itemMapper.updateItemStatusWithCondition(r.getItemId(), ItemStatusEnum.WAIT_HANDOVER.name(),
                ItemStatusEnum.CLAIMED.name(), uid, "交接完成");
        log.record(BizTypeEnum.HANDOVER.name(), id, r.getStatus(), HandoverStatusEnum.COMPLETED.name(), uid,
                "输入交接码完成交接");
        log.record(BizTypeEnum.CLAIM.name(), r.getClaimId(), ClaimStatusEnum.APPROVED.name(),
                ClaimStatusEnum.COMPLETED.name(), uid, "交接完成");
        log.record(BizTypeEnum.ITEM.name(), r.getItemId(), ItemStatusEnum.WAIT_HANDOVER.name(),
                ItemStatusEnum.CLAIMED.name(), uid, "交接完成");
        both(r, "交接已完成", "物品认领流程已归档", id);
    }

    @Transactional
    public void cancel(Long id, String remark, Long uid) {
        HandoverRecord r = req(id);
        assertP(r, uid);
        if (handoverMapper.cancelHandover(id, remark) == 0)
            throw new BusinessException("当前状态不允许取消交接");
        claimMapper.rollbackApprovedClaim(r.getClaimId(), ClaimStatusEnum.INVALID.name(), "handover cancelled");
        itemMapper.updateStatusIfCurrent(r.getItemId(), ItemStatusEnum.WAIT_HANDOVER.name(), ItemStatusEnum.AVAILABLE.name());
        log.record(BizTypeEnum.HANDOVER.name(), id, r.getStatus(), HandoverStatusEnum.CANCELLED.name(), uid, remark);
        log.record(BizTypeEnum.CLAIM.name(), r.getClaimId(), ClaimStatusEnum.APPROVED.name(), ClaimStatusEnum.INVALID.name(),
                uid, "handover cancelled");
        log.record(BizTypeEnum.ITEM.name(), r.getItemId(), ItemStatusEnum.WAIT_HANDOVER.name(), ItemStatusEnum.AVAILABLE.name(),
                uid, "handover cancelled");
        both(r, "交接已取消", remark, id);
    }

    public void updateRemark(Long id, String remark) {
        if (handoverMapper.updateRemark(id, remark) == 0)
            throw new BusinessException("交接记录不存在");
    }

    private HandoverRecord req(Long id) {
        HandoverRecord r = handoverMapper.selectById(id);
        if (r == null)
            throw new BusinessException("交接记录不存在");
        return r;
    }

    private void assertP(HandoverRecord r, Long uid) {
        if (!UserContext.isAdmin() && !r.getPublisherId().equals(uid) && !r.getApplicantId().equals(uid))
            throw new BusinessException("无权操作该交接记录");
    }

    private void both(HandoverRecord r, String title, String content, Long id) {
        notice.send(r.getPublisherId(), title, content, BizTypeEnum.HANDOVER.name(), id);
        notice.send(r.getApplicantId(), title, content, BizTypeEnum.HANDOVER.name(), id);
    }
}
