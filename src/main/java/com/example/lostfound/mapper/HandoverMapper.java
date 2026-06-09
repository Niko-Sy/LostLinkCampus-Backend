package com.example.lostfound.mapper;

import com.example.lostfound.dto.HandoverQueryDTO;
import com.example.lostfound.entity.HandoverRecord;
import com.example.lostfound.vo.HandoverVO;
import java.time.LocalDateTime;
import java.util.*;
import org.apache.ibatis.annotations.Param;

public interface HandoverMapper {
    int insert(HandoverRecord record);

    HandoverRecord selectById(@Param("id") Long id);

    HandoverVO selectDetailById(@Param("id") Long id);

    List<HandoverVO> selectHandoverPage(HandoverQueryDTO dto);

    long countHandoverPage(HandoverQueryDTO dto);

    int updateAppointment(@Param("id") Long id, @Param("appointTime") LocalDateTime appointTime,
            @Param("appointLocation") String appointLocation);

    int confirmAppointment(@Param("id") Long id);

    int completeHandover(@Param("id") Long id);

    int cancelHandover(@Param("id") Long id, @Param("remark") String remark);

    int updateRemark(@Param("id") Long id, @Param("remark") String remark);

    List<HandoverRecord> selectExpiredHandovers(@Param("limit") Integer limit);

    int batchExpireHandovers(@Param("ids") List<Long> ids);
}
