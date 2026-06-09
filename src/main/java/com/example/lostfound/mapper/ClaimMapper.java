package com.example.lostfound.mapper;

import com.example.lostfound.dto.ClaimQueryDTO;
import com.example.lostfound.entity.ClaimApplication;
import com.example.lostfound.vo.ClaimDetailVO;
import java.time.LocalDateTime;
import java.util.*;
import org.apache.ibatis.annotations.Param;

public interface ClaimMapper {
    int insert(ClaimApplication claim);

    ClaimApplication selectById(@Param("id") Long id);

    ClaimApplication selectByItemAndApplicant(@Param("itemId") Long itemId, @Param("applicantId") Long applicantId);

    ClaimDetailVO selectDetailById(@Param("id") Long id);

    List<ClaimDetailVO> selectClaimPage(ClaimQueryDTO dto);

    long countClaimPage(ClaimQueryDTO dto);

    int updateNeedMore(@Param("claimId") Long claimId, @Param("adminId") Long adminId, @Param("remark") String remark,
            @Param("deadline") LocalDateTime deadline);

    int supplementClaim(@Param("claimId") Long claimId, @Param("applicantId") Long applicantId,
            @Param("proofInfo") String proofInfo, @Param("featureDesc") String featureDesc);

    int approveClaim(@Param("claimId") Long claimId, @Param("adminId") Long adminId, @Param("remark") String remark);

    int rejectClaim(@Param("claimId") Long claimId, @Param("adminId") Long adminId, @Param("remark") String remark);

    int cancelClaim(@Param("claimId") Long claimId, @Param("applicantId") Long applicantId);

    int completeClaim(@Param("claimId") Long claimId);

    int invalidateOtherClaims(@Param("itemId") Long itemId, @Param("approvedClaimId") Long approvedClaimId);

    int invalidateClaimsByExpiredItems(@Param("itemIds") List<Long> itemIds);

    int countActiveClaimsByItemId(@Param("itemId") Long itemId);

    int countUserClaimsByItemId(@Param("itemId") Long itemId, @Param("userId") Long userId);

    int rollbackApprovedClaim(@Param("claimId") Long claimId, @Param("status") String status,
            @Param("remark") String remark);
}
