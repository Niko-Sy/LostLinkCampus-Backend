package com.example.lostfound.service;

import com.example.lostfound.common.PageResult;
import com.example.lostfound.dto.*;
import com.example.lostfound.vo.*;

public interface ClaimService {
    Long apply(Long itemId, ClaimApplyDTO dto, Long applicantId);

    PageResult<ClaimDetailVO> page(ClaimQueryDTO dto);

    ClaimDetailVO detail(Long id, Long currentUserId);

    void supplement(Long id, ClaimApplyDTO dto, Long applicantId);

    void cancel(Long id, Long applicantId);

    void approve(Long id, Long adminId, ClaimReviewDTO dto);

    void reject(Long id, Long adminId, ClaimReviewDTO dto);

    void needMore(Long id, Long adminId, ClaimReviewDTO dto);
}
