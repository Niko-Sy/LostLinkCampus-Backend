package com.example.lostfound.mapper;

import com.example.lostfound.entity.ItemImage;
import java.util.*;
import org.apache.ibatis.annotations.Param;

public interface ItemImageMapper {
    int batchInsert(@Param("images") List<ItemImage> images);

    List<String> selectUrlsByItemId(@Param("itemId") Long itemId);

    int deleteByItemId(@Param("itemId") Long itemId);
}
