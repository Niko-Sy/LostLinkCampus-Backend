package com.example.lostfound.service.impl;

import com.example.lostfound.common.PageResult;
import com.example.lostfound.entity.OperationLog;
import com.example.lostfound.mapper.OperationLogMapper;
import com.example.lostfound.service.OperationLogService;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

@Service
public class OperationLogServiceImpl implements OperationLogService {
    private final OperationLogMapper mapper;

    public OperationLogServiceImpl(OperationLogMapper mapper) {
        this.mapper = mapper;
    }

    public PageResult<OperationLog> page(Integer pageNum, Integer pageSize) {
        int p = pageNum == null || pageNum < 1 ? 1 : pageNum, s = pageSize == null || pageSize < 1 ? 10 : pageSize;
        return PageResult.of(mapper.countPage(), p, s, mapper.selectPage((p - 1) * s, s));
    }

    public void clearBefore(LocalDateTime beforeTime) {
        mapper.clearBefore(beforeTime);
    }
}
