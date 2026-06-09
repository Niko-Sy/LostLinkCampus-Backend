package com.example.lostfound.mapper;

import com.example.lostfound.dto.ItemQueryDTO;
import com.example.lostfound.entity.LostFoundItem;
import com.example.lostfound.vo.*;
import java.time.LocalDateTime;
import java.util.*;
import org.apache.ibatis.annotations.Param;

public interface ItemMapper {
    int insert(LostFoundItem item);

    LostFoundItem selectById(@Param("id") Long id);

    ItemDetailVO selectDetailById(@Param("id") Long id);

    List<ItemListVO> selectItemPage(ItemQueryDTO dto);

    long countItemPage(ItemQueryDTO dto);

    List<ItemListVO> selectSimilarItems(@Param("itemType") String itemType, @Param("categoryId") Long categoryId,
            @Param("keyword") String keyword, @Param("location") String location,
            @Param("eventTime") LocalDateTime eventTime);

    int updateUserEditable(LostFoundItem item);

    int updateItemStatusWithCondition(@Param("itemId") Long itemId, @Param("oldStatus") String oldStatus,
            @Param("newStatus") String newStatus, @Param("operatorId") Long operatorId, @Param("remark") String remark);

    int approveItem(@Param("id") Long id, @Param("adminId") Long adminId, @Param("remark") String remark);

    int rejectItem(@Param("id") Long id, @Param("adminId") Long adminId, @Param("reason") String reason);

    int removeItem(@Param("id") Long id, @Param("reason") String reason);

    int withdrawItem(@Param("id") Long id, @Param("userId") Long userId, @Param("reason") String reason);

    int deleteUserItem(@Param("id") Long id, @Param("userId") Long userId);

    int countEffectiveClaims(@Param("itemId") Long itemId);

    int markFound(@Param("id") Long id, @Param("userId") Long userId);

    int increaseViewCount(@Param("id") Long id);

    int increaseClaimCount(@Param("id") Long id);

    int updateStatus(@Param("id") Long id, @Param("status") String status);

    int updateStatusIfCurrent(@Param("id") Long id, @Param("oldStatus") String oldStatus,
            @Param("newStatus") String newStatus);

    List<LostFoundItem> selectExpiredItems(@Param("limit") Integer limit);

    int batchExpireItems(@Param("itemIds") List<Long> itemIds);
}
