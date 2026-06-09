package com.example.lostfound.service.impl;

import com.example.lostfound.common.PageResult;
import com.example.lostfound.dto.*;
import com.example.lostfound.entity.*;
import com.example.lostfound.enums.*;
import com.example.lostfound.exception.BusinessException;
import com.example.lostfound.mapper.*;
import com.example.lostfound.service.*;
import com.example.lostfound.utils.*;
import com.example.lostfound.vo.*;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ItemServiceImpl implements ItemService {
    private final ItemMapper itemMapper;
    private final ItemImageMapper imageMapper;
    private final ClaimMapper claimMapper;
    private final CategoryMapper categoryMapper;
    private final UserMapper userMapper;
    private final StatusLogService log;
    private final NoticeService notice;

    public ItemServiceImpl(ItemMapper itemMapper, ItemImageMapper imageMapper, ClaimMapper claimMapper, CategoryMapper categoryMapper,
            UserMapper userMapper, StatusLogService log, NoticeService notice) {
        this.itemMapper = itemMapper;
        this.imageMapper = imageMapper;
        this.claimMapper = claimMapper;
        this.categoryMapper = categoryMapper;
        this.userMapper = userMapper;
        this.log = log;
        this.notice = notice;
    }

    public PageResult<ItemListVO> page(ItemQueryDTO dto, boolean publicOnly) {
        if (publicOnly && (dto.getStatus() == null || dto.getStatus().isBlank()))
            dto.setStatus(ItemStatusEnum.AVAILABLE.name());
        return PageResult.of(itemMapper.countItemPage(dto), dto.getPageNum(), dto.getPageSize(),
                itemMapper.selectItemPage(dto));
    }

    public ItemDetailVO detail(Long id) {
        ItemDetailVO d = itemMapper.selectDetailById(id);
        if (d == null)
            throw new BusinessException("物品不存在");
        d.setImageUrls(imageMapper.selectUrlsByItemId(id));
        return d;
    }

    public ItemDetailVO publicDetail(Long id) {
        ItemDetailVO d = detail(id);
        if (!ItemStatusEnum.AVAILABLE.name().equals(d.getStatus())) {
            throw new BusinessException("物品不存在或未公开展示");
        }
        hideContactIfNeeded(d, false);
        return d;
    }

    public ItemDetailVO detailForUser(Long id, Long userId) {
        ItemDetailVO d = detail(id);
        boolean fullVisible = UserContext.isAdmin()
                || d.getUserId().equals(userId)
                || claimMapper.countUserClaimsByItemId(id, userId) > 0;
        if (!fullVisible && !ItemStatusEnum.AVAILABLE.name().equals(d.getStatus())) {
            throw new BusinessException("物品不存在或未公开展示");
        }
        hideContactIfNeeded(d, fullVisible);
        return d;
    }

    public void increaseView(Long id) {
        itemMapper.increaseViewCount(id);
    }

    public List<ItemListVO> similar(ItemPublishDTO dto) {
        return itemMapper.selectSimilarItems(dto.getItemType(), dto.getCategoryId(), dto.getTitle(), dto.getLocation(),
                dto.getEventTime());
    }

    @Transactional
    public Long publish(ItemPublishDTO dto, Long userId) {
        validate(dto, userId);
        boolean dup = similar(dto).stream().anyMatch(i -> SimilarityUtil.score(dto.getTitle(), i.getTitle()) >= 0.8
                || SimilarityUtil.score(dto.getLocation(), i.getLocation()) >= 0.9);
        if (dup)
            throw new BusinessException("疑似重复发布，请检查已有相似信息");
        LostFoundItem item = build(dto, userId);
        item.setStatus(ItemStatusEnum.PENDING_REVIEW.name());
        itemMapper.insert(item);
        saveImages(item.getId(), dto.getImageUrls());
        log.record(BizTypeEnum.ITEM.name(), item.getId(), null, item.getStatus(), userId, "用户发布物品，等待审核");
        for (Long adminId : userMapper.selectAdminIds())
            notice.send(adminId, "新的物品待审核", item.getTitle(), BizTypeEnum.ITEM.name(), item.getId());
        return item.getId();
    }

    @Transactional
    public void update(Long id, ItemPublishDTO dto, Long userId) {
        validate(dto, userId);
        LostFoundItem old = req(id);
        if (!old.getUserId().equals(userId))
            throw new BusinessException("只能修改本人发布的信息");
        LostFoundItem item = build(dto, userId);
        item.setId(id);
        if (itemMapper.updateUserEditable(item) == 0)
            throw new BusinessException("当前状态不允许修改");
        imageMapper.deleteByItemId(id);
        saveImages(id, dto.getImageUrls());
        log.record(BizTypeEnum.ITEM.name(), id, old.getStatus(), ItemStatusEnum.PENDING_REVIEW.name(), userId,
                "修改后重新提交审核");
    }

    @Transactional
    public void removeMine(Long id, Long userId, String reason) {
        LostFoundItem item = req(id);
        if (!item.getUserId().equals(userId))
            throw new BusinessException("只能下架本人发布的信息");
        if (itemMapper.removeItem(id, reason == null ? "发布人主动下架" : reason) == 0)
            throw new BusinessException("当前状态不允许下架");
        log.record(BizTypeEnum.ITEM.name(), id, item.getStatus(), ItemStatusEnum.REMOVED.name(), userId, "发布人主动下架");
    }

    @Transactional
    public void withdraw(Long id, Long userId) {
        LostFoundItem item = req(id);
        if (!item.getUserId().equals(userId))
            throw new BusinessException("只能撤回本人发布的信息");
        if (itemMapper.withdrawItem(id, userId, "publisher withdraw") == 0)
            throw new BusinessException("仅待审核信息可撤回");
        log.record(BizTypeEnum.ITEM.name(), id, item.getStatus(), ItemStatusEnum.REMOVED.name(), userId, "publisher withdraw");
    }

    @Transactional
    public void deleteMine(Long id, Long userId) {
        LostFoundItem item = req(id);
        if (!item.getUserId().equals(userId))
            throw new BusinessException("只能删除本人发布的信息");
        if (itemMapper.countEffectiveClaims(id) > 0)
            throw new BusinessException("存在有效认领流程，不能删除");
        imageMapper.deleteByItemId(id);
        if (itemMapper.deleteUserItem(id, userId) == 0)
            throw new BusinessException("当前状态不允许删除");
        log.record(BizTypeEnum.ITEM.name(), id, item.getStatus(), "DELETED", userId, "publisher delete");
    }

    @Transactional
    public void markFound(Long id, Long userId) {
        LostFoundItem item = req(id);
        if (itemMapper.markFound(id, userId) == 0)
            throw new BusinessException("仅失物发布人可在展示中状态标记找回");
        log.record(BizTypeEnum.ITEM.name(), id, item.getStatus(), ItemStatusEnum.CLAIMED.name(), userId, "发布人确认找回");
    }

    @Transactional
    public void approve(Long id, Long adminId, String remark) {
        LostFoundItem item = req(id);
        if (itemMapper.approveItem(id, adminId, remark) == 0)
            throw new BusinessException("仅待审核物品可审核通过");
        log.record(BizTypeEnum.ITEM.name(), id, item.getStatus(), ItemStatusEnum.AVAILABLE.name(), adminId, "管理员审核通过");
        notice.send(item.getUserId(), "物品审核通过", item.getTitle(), BizTypeEnum.ITEM.name(), id);
    }

    @Transactional
    public void batchApprove(List<Long> ids, Long adminId, String remark) {
        if (ids == null || ids.isEmpty())
            throw new BusinessException("请选择要审核的物品");
        for (Long id : ids) {
            approve(id, adminId, remark);
        }
    }

    @Transactional
    public void reject(Long id, Long adminId, ItemReviewDTO dto) {
        LostFoundItem item = req(id);
        if (itemMapper.rejectItem(id, adminId, dto.getReason()) == 0)
            throw new BusinessException("仅待审核物品可驳回");
        log.record(BizTypeEnum.ITEM.name(), id, item.getStatus(), ItemStatusEnum.REJECTED.name(), adminId,
                dto.getReason());
        notice.send(item.getUserId(), "物品审核未通过", dto.getReason(), BizTypeEnum.ITEM.name(), id);
    }

    @Transactional
    public void adminRemove(Long id, String reason) {
        LostFoundItem item = req(id);
        if (itemMapper.removeItem(id, reason) == 0)
            throw new BusinessException("当前状态不允许下架");
        log.record(BizTypeEnum.ITEM.name(), id, item.getStatus(), ItemStatusEnum.REMOVED.name(), null, reason);
        notice.send(item.getUserId(), "物品被管理员下架", reason, BizTypeEnum.ITEM.name(), id);
    }

    @Transactional
    public void batchAdminRemove(List<Long> ids, String reason) {
        if (ids == null || ids.isEmpty())
            throw new BusinessException("请选择要下架的物品");
        for (Long id : ids) {
            adminRemove(id, reason);
        }
    }

    public List<ItemListVO> similarByItemId(Long id) {
        LostFoundItem item = req(id);
        return itemMapper.selectSimilarItems(item.getItemType(), item.getCategoryId(), item.getTitle(), item.getLocation(),
                item.getEventTime());
    }

    private void validate(ItemPublishDTO dto, Long userId) {
        SysUser u = userMapper.selectById(userId);
        if (u == null || u.getStatus() == null || u.getStatus() != 1)
            throw new BusinessException("用户不存在或已禁用");
        ItemCategory c = categoryMapper.selectById(dto.getCategoryId());
        if (c == null || c.getStatus() == null || c.getStatus() != 1)
            throw new BusinessException("分类不存在或已禁用");
        try {
            ItemTypeEnum.valueOf(dto.getItemType());
        } catch (Exception e) {
            throw new BusinessException("物品类型必须为 LOST 或 FOUND");
        }
        LocalDateTime ex = dto.getExpireTime() == null ? DateUtil.defaultExpireTime(dto.getEventTime())
                : dto.getExpireTime();
        if (ex.isBefore(LocalDateTime.now()))
            throw new BusinessException("有效期不能早于当前时间");
    }

    private LostFoundItem build(ItemPublishDTO dto, Long userId) {
        LostFoundItem i = new LostFoundItem();
        i.setUserId(userId);
        i.setCategoryId(dto.getCategoryId());
        i.setItemType(dto.getItemType());
        i.setTitle(dto.getTitle());
        i.setDescription(dto.getDescription());
        i.setLocation(dto.getLocation());
        i.setEventTime(dto.getEventTime());
        i.setContactInfo(dto.getContactInfo());
        i.setIsPublicContact(dto.getIsPublicContact() == null ? 0 : dto.getIsPublicContact());
        i.setExpireTime(
                dto.getExpireTime() == null ? DateUtil.defaultExpireTime(dto.getEventTime()) : dto.getExpireTime());
        return i;
    }

    private LostFoundItem req(Long id) {
        LostFoundItem i = itemMapper.selectById(id);
        if (i == null)
            throw new BusinessException("物品不存在");
        return i;
    }

    private void hideContactIfNeeded(ItemDetailVO d, boolean fullVisible) {
        if (!fullVisible && (d.getIsPublicContact() == null || d.getIsPublicContact() != 1)) {
            d.setContactInfo(null);
        }
    }

    private void saveImages(Long itemId, List<String> urls) {
        if (urls == null || urls.isEmpty())
            return;
        List<ItemImage> images = new ArrayList<>();
        for (int x = 0; x < urls.size(); x++) {
            ItemImage im = new ItemImage();
            im.setItemId(itemId);
            im.setImageUrl(urls.get(x));
            im.setSortOrder(x);
            images.add(im);
        }
        imageMapper.batchInsert(images);
    }
}
