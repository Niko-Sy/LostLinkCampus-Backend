package com.example.lostfound.mapper;

import com.example.lostfound.entity.ItemCategory;
import java.util.*;
import org.apache.ibatis.annotations.Param;

public interface CategoryMapper {
    int insert(ItemCategory category);

    ItemCategory selectById(@Param("id") Long id);

    ItemCategory selectByName(@Param("categoryName") String categoryName);

    List<ItemCategory> selectEnabledCategories();

    List<ItemCategory> selectAdminCategories();

    int update(ItemCategory category);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int deleteById(@Param("id") Long id);

    int countItems(@Param("id") Long id);
}
