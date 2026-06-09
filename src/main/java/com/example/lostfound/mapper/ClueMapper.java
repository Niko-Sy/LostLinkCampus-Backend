package com.example.lostfound.mapper;

import com.example.lostfound.entity.ClueRecord;
import java.util.*;
import org.apache.ibatis.annotations.Param;

public interface ClueMapper {
    int insert(ClueRecord clue);

    ClueRecord selectById(@Param("id") Long id);

    List<ClueRecord> selectByItemId(@Param("itemId") Long itemId);

    List<ClueRecord> selectMyClues(@Param("userId") Long userId);

    int updateStatus(@Param("id") Long id, @Param("status") String status);
}
