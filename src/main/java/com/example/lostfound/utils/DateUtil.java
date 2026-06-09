package com.example.lostfound.utils;

import java.time.LocalDateTime;

public final class DateUtil {
    private DateUtil() {
    }

    public static LocalDateTime defaultExpireTime(LocalDateTime eventTime) {
        return (eventTime == null ? LocalDateTime.now() : eventTime).plusDays(30);
    }
}
