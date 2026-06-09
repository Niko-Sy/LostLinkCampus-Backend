package com.example.lostfound.interceptor;

import com.example.lostfound.common.*;
import com.example.lostfound.entity.SysUser;
import com.example.lostfound.exception.UnauthorizedException;
import com.example.lostfound.mapper.UserMapper;
import com.example.lostfound.utils.*;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtAuthInterceptor implements HandlerInterceptor {
    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;

    public JwtAuthInterceptor(JwtUtil jwtUtil, UserMapper userMapper) {
        this.jwtUtil = jwtUtil;
        this.userMapper = userMapper;
    }

    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod()) || isPublicRequest(request))
            return true;
        String h = request.getHeader(Constants.AUTH_HEADER);
        if (h == null || !h.startsWith(Constants.TOKEN_PREFIX))
            throw new UnauthorizedException("请先登录");
        LoginUser loginUser;
        try {
            loginUser = jwtUtil.parse(h.substring(Constants.TOKEN_PREFIX.length()));
        } catch (Exception e) {
            throw new UnauthorizedException("登录已过期，请重新登录");
        }
        SysUser user = userMapper.selectById(loginUser.getId());
        if (user == null || user.getStatus() == null || user.getStatus() != 1)
            throw new UnauthorizedException("账号不存在或已被禁用");
        UserContext.set(new LoginUser(user.getId(), user.getUsername(), user.getNickname(), user.getRole()));
        return true;
    }

    private boolean isPublicRequest(HttpServletRequest request) {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        if ("/api/auth/login".equals(uri) || "/api/auth/register".equals(uri)) {
            return true;
        }
        if (uri.startsWith("/api/files/static/")) {
            return true;
        }
        if ("GET".equalsIgnoreCase(method) && "/api/categories".equals(uri)) {
            return true;
        }
        if ("GET".equalsIgnoreCase(method) && "/api/items".equals(uri)) {
            return true;
        }
        if ("GET".equalsIgnoreCase(method) && uri.matches("/api/items/\\d+")) {
            return true;
        }
        return "POST".equalsIgnoreCase(method) && uri.matches("/api/items/\\d+/view/increase");
    }

    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
            Exception ex) {
        UserContext.clear();
    }
}
