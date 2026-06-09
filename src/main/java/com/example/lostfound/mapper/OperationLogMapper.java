package com.example.lostfound.mapper;

import com.example.lostfound.entity.OperationLog;
import java.time.LocalDateTime;
import java.util.*;
import org.apache.ibatis.annotations.Param;

public interface OperationLogMapper {
    int insert(OperationLog log);

    List<OperationLog> selectPage(@Param("offset") int offset, @Param("pageSize") int pageSize);

    long countPage();

    int clearBefore(@Param("beforeTime") LocalDateTime beforeTime);
}
