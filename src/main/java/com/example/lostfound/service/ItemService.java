package com.example.lostfound.service;

import com.example.lostfound.common.PageResult;
import com.example.lostfound.dto.*;
import com.example.lostfound.vo.*;
import java.util.*;

public interface ItemService {
    PageResult<ItemListVO> page(ItemQueryDTO dto, boolean publicOnly);

    ItemDetailVO detail(Long id);

    ItemDetailVO publicDetail(Long id);

    ItemDetailVO detailForUser(Long id, Long userId);

    void increaseView(Long id);

    List<ItemListVO> similar(ItemPublishDTO dto);

    Long publish(ItemPublishDTO dto, Long userId);

    void update(Long id, ItemPublishDTO dto, Long userId);

    void removeMine(Long id, Long userId, String reason);

    void withdraw(Long id, Long userId);

    void deleteMine(Long id, Long userId);

    void markFound(Long id, Long userId);

    void approve(Long id, Long adminId, String remark);

    void batchApprove(List<Long> ids, Long adminId, String remark);

    void reject(Long id, Long adminId, ItemReviewDTO dto);

    void adminRemove(Long id, String reason);

    void batchAdminRemove(List<Long> ids, String reason);

    List<ItemListVO> similarByItemId(Long id);
}
