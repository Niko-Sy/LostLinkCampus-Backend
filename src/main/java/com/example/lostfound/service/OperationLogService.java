package com.example.lostfound.service;

import com.example.lostfound.common.PageResult;
import com.example.lostfound.entity.OperationLog;
import java.time.LocalDateTime;

public interface OperationLogService {
    PageResult<OperationLog> page(Integer pageNum, Integer pageSize);

    void clearBefore(LocalDateTime beforeTime);
}
