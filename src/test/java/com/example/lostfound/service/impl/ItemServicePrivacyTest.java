package com.example.lostfound.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.lostfound.enums.ItemStatusEnum;
import com.example.lostfound.exception.BusinessException;
import com.example.lostfound.mapper.CategoryMapper;
import com.example.lostfound.mapper.ClaimMapper;
import com.example.lostfound.mapper.ItemImageMapper;
import com.example.lostfound.mapper.ItemMapper;
import com.example.lostfound.mapper.UserMapper;
import com.example.lostfound.service.NoticeService;
import com.example.lostfound.service.StatusLogService;
import com.example.lostfound.vo.ItemDetailVO;
import java.util.List;
import org.junit.jupiter.api.Test;

class ItemServicePrivacyTest {
    private final ItemMapper itemMapper = mock(ItemMapper.class);
    private final ItemImageMapper imageMapper = mock(ItemImageMapper.class);
    private final ClaimMapper claimMapper = mock(ClaimMapper.class);
    private final ItemServiceImpl service = new ItemServiceImpl(itemMapper, imageMapper, claimMapper,
            mock(CategoryMapper.class), mock(UserMapper.class), mock(StatusLogService.class), mock(NoticeService.class));

    @Test
    void publicDetailHidesPrivateContact() {
        when(itemMapper.selectDetailById(1L)).thenReturn(detail(1L, 10L, ItemStatusEnum.AVAILABLE.name(), 0));
        when(imageMapper.selectUrlsByItemId(1L)).thenReturn(List.of("/a.jpg"));

        ItemDetailVO result = service.publicDetail(1L);

        assertNull(result.getContactInfo());
        assertEquals(List.of("/a.jpg"), result.getImageUrls());
    }

    @Test
    void publicDetailShowsPublicContact() {
        when(itemMapper.selectDetailById(1L)).thenReturn(detail(1L, 10L, ItemStatusEnum.AVAILABLE.name(), 1));

        ItemDetailVO result = service.publicDetail(1L);

        assertEquals("13800000000", result.getContactInfo());
    }

    @Test
    void relatedClaimantCanSeePrivateContact() {
        when(itemMapper.selectDetailById(1L)).thenReturn(detail(1L, 10L, ItemStatusEnum.AVAILABLE.name(), 0));
        when(claimMapper.countUserClaimsByItemId(1L, 20L)).thenReturn(1);

        ItemDetailVO result = service.detailForUser(1L, 20L);

        assertEquals("13800000000", result.getContactInfo());
    }

    @Test
    void publicDetailRejectsNonAvailableItem() {
        when(itemMapper.selectDetailById(1L)).thenReturn(detail(1L, 10L, ItemStatusEnum.PENDING_REVIEW.name(), 1));

        assertThrows(BusinessException.class, () -> service.publicDetail(1L));
    }

    private ItemDetailVO detail(Long id, Long publisherId, String status, Integer isPublicContact) {
        ItemDetailVO detail = new ItemDetailVO();
        detail.setId(id);
        detail.setUserId(publisherId);
        detail.setStatus(status);
        detail.setIsPublicContact(isPublicContact);
        detail.setContactInfo("13800000000");
        return detail;
    }
}
