package com.example.lostfound.service;

import com.example.lostfound.dto.CategoryDTO;
import com.example.lostfound.entity.ItemCategory;
import java.util.*;

public interface CategoryService {
    List<ItemCategory> enabled();

    List<ItemCategory> adminList();

    ItemCategory detail(Long id);

    Long create(CategoryDTO dto);

    void update(Long id, CategoryDTO dto);

    void enable(Long id);

    void disable(Long id);

    void delete(Long id);
}
