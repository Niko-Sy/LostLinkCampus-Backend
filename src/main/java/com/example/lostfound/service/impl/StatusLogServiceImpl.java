package com.example.lostfound.service.impl;

import com.example.lostfound.common.PageResult;
import com.example.lostfound.entity.StatusLog;
import com.example.lostfound.mapper.StatusLogMapper;
import com.example.lostfound.service.StatusLogService;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class StatusLogServiceImpl implements StatusLogService {
    private final StatusLogMapper mapper;

    public StatusLogServiceImpl(StatusLogMapper mapper) {
        this.mapper = mapper;
    }

    public void record(String bizType, Long bizId, String oldStatus, String newStatus, Long operatorId, String remark) {
        StatusLog l = new StatusLog();
        l.setBizType(bizType);
        l.setBizId(bizId);
        l.setOldStatus(oldStatus);
        l.setNewStatus(newStatus);
        l.setOperatorId(operatorId);
        l.setRemark(remark);
        mapper.insert(l);
    }

    public List<StatusLog> timeline(String bizType, Long bizId) {
        return mapper.selectByBiz(bizType, bizId);
    }

    public PageResult<StatusLog> page(Integer pageNum, Integer pageSize) {
        int p = pageNum == null || pageNum < 1 ? 1 : pageNum, s = pageSize == null || pageSize < 1 ? 10 : pageSize;
        return PageResult.of(mapper.countPage(), p, s, mapper.selectPage((p - 1) * s, s));
    }
}
