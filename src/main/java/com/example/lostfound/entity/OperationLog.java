package com.example.lostfound.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class OperationLog {
    private Long id;
    private Long userId;
    private String module;
    private String operation;
    private String requestMethod;
    private String requestUrl;
    private String requestParam;
    private String ipAddress;
    private String resultStatus;
    private String errorMsg;
    private LocalDateTime createTime;
}
