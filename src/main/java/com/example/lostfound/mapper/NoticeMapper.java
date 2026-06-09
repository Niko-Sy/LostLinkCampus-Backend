package com.example.lostfound.mapper;

import com.example.lostfound.entity.MessageNotice;
import java.util.*;
import org.apache.ibatis.annotations.Param;

public interface NoticeMapper {
    int insert(MessageNotice notice);

    int batchInsert(@Param("notices") List<MessageNotice> notices);

    List<MessageNotice> selectByUserId(@Param("userId") Long userId, @Param("offset") int offset,
            @Param("pageSize") int pageSize);

    long countByUserId(@Param("userId") Long userId);

    long countUnread(@Param("userId") Long userId);

    int markRead(@Param("id") Long id, @Param("userId") Long userId);

    int markAllRead(@Param("userId") Long userId);

    int deleteMine(@Param("id") Long id, @Param("userId") Long userId);
}
