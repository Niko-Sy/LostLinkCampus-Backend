package com.example.lostfound.service;

import com.example.lostfound.common.PageResult;
import com.example.lostfound.entity.StatusLog;
import java.util.*;

public interface StatusLogService {
    void record(String bizType, Long bizId, String oldStatus, String newStatus, Long operatorId, String remark);

    List<StatusLog> timeline(String bizType, Long bizId);

    PageResult<StatusLog> page(Integer pageNum, Integer pageSize);
}
