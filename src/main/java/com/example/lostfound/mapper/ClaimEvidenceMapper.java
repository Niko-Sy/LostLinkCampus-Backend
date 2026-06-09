package com.example.lostfound.mapper;

import com.example.lostfound.entity.ClaimEvidence;
import java.util.*;
import org.apache.ibatis.annotations.Param;

public interface ClaimEvidenceMapper {
    int batchInsert(@Param("evidences") List<ClaimEvidence> evidences);

    List<String> selectUrlsByClaimId(@Param("claimId") Long claimId);
}
