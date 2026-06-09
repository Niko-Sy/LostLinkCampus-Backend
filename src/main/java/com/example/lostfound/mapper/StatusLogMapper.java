package com.example.lostfound.mapper;

import com.example.lostfound.entity.StatusLog;
import java.util.*;
import org.apache.ibatis.annotations.Param;

public interface StatusLogMapper {
    int insert(StatusLog log);

    int batchInsert(@Param("logs") List<StatusLog> logs);

    List<StatusLog> selectByBiz(@Param("bizType") String bizType, @Param("bizId") Long bizId);

    List<StatusLog> selectPage(@Param("offset") int offset, @Param("pageSize") int pageSize);

    long countPage();
}
