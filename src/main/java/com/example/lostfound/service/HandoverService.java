package com.example.lostfound.service;

import com.example.lostfound.common.PageResult;
import com.example.lostfound.dto.*;
import com.example.lostfound.vo.HandoverVO;

public interface HandoverService {
    PageResult<HandoverVO> page(HandoverQueryDTO dto);

    HandoverVO detail(Long id, Long currentUserId);

    void updateAppointment(Long id, HandoverAppointmentDTO dto, Long currentUserId);

    void confirm(Long id, Long currentUserId);

    void complete(Long id, HandoverCompleteDTO dto, Long currentUserId);

    void cancel(Long id, String remark, Long currentUserId);

    void updateRemark(Long id, String remark);
}
