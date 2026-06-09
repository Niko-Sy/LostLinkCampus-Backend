package com.example.lostfound.utils;

import com.example.lostfound.common.*;
import com.example.lostfound.exception.UnauthorizedException;

public final class UserContext {
    private static final ThreadLocal<LoginUser> CURRENT = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        CURRENT.set(user);
    }

    public static LoginUser get() {
        LoginUser user = CURRENT.get();
        if (user == null)
            throw new UnauthorizedException("请先登录");
        return user;
    }

    public static Long getUserId() {
        return get().getId();
    }

    public static boolean isAdmin() {
        LoginUser user = CURRENT.get();
        return user != null && Constants.ROLE_ADMIN.equals(user.getRole());
    }

    public static void clear() {
        CURRENT.remove();
    }
}
