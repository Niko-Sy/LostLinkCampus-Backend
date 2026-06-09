package com.example.lostfound.interceptor;

import com.example.lostfound.annotation.OperationLog;
import com.example.lostfound.mapper.OperationLogMapper;
import com.example.lostfound.utils.UserContext;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class OperationLogInterceptor implements HandlerInterceptor {
    private final OperationLogMapper operationLogMapper;

    public OperationLogInterceptor(OperationLogMapper operationLogMapper) {
        this.operationLogMapper = operationLogMapper;
    }

    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
            Exception ex) {
        if (!(handler instanceof HandlerMethod m))
            return;
        OperationLog a = m.getMethodAnnotation(OperationLog.class);
        if (a == null)
            return;
        com.example.lostfound.entity.OperationLog log = new com.example.lostfound.entity.OperationLog();
        try {
            log.setUserId(UserContext.get().getId());
        } catch (Exception ignored) {
            log.setUserId(null);
        }
        log.setModule(a.module());
        log.setOperation(a.operation());
        log.setRequestMethod(request.getMethod());
        log.setRequestUrl(request.getRequestURI());
        log.setRequestParam(request.getQueryString());
        log.setIpAddress(request.getRemoteAddr());
        log.setResultStatus(ex == null && response.getStatus() < 400 ? "SUCCESS" : "FAIL");
        log.setErrorMsg(ex == null ? null : ex.getMessage());
        operationLogMapper.insert(log);
    }
}
