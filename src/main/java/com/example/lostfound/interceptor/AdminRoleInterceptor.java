package com.example.lostfound.interceptor;

import com.example.lostfound.exception.ForbiddenException;
import com.example.lostfound.utils.UserContext;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminRoleInterceptor implements HandlerInterceptor {
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!UserContext.isAdmin())
            throw new ForbiddenException("无权限执行该操作");
        return true;
    }
}
