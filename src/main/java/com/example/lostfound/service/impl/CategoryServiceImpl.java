package com.example.lostfound.service.impl;

import com.example.lostfound.dto.CategoryDTO;
import com.example.lostfound.entity.ItemCategory;
import com.example.lostfound.exception.BusinessException;
import com.example.lostfound.mapper.CategoryMapper;
import com.example.lostfound.service.CategoryService;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryServiceImpl implements CategoryService {
    private final CategoryMapper mapper;

    public CategoryServiceImpl(CategoryMapper mapper) {
        this.mapper = mapper;
    }

    public List<ItemCategory> enabled() {
        return mapper.selectEnabledCategories();
    }

    public List<ItemCategory> adminList() {
        return mapper.selectAdminCategories();
    }

    public ItemCategory detail(Long id) {
        ItemCategory category = mapper.selectById(id);
        if (category == null)
            throw new BusinessException("分类不存在");
        return category;
    }

    @Transactional
    public Long create(CategoryDTO dto) {
        if (mapper.selectByName(dto.getCategoryName()) != null)
            throw new BusinessException("分类名称已存在");
        ItemCategory c = new ItemCategory();
        c.setCategoryName(dto.getCategoryName());
        c.setIcon(dto.getIcon());
        c.setSortOrder(dto.getSortOrder());
        c.setStatus(1);
        mapper.insert(c);
        return c.getId();
    }

    @Transactional
    public void update(Long id, CategoryDTO dto) {
        ItemCategory c = mapper.selectById(id);
        if (c == null)
            throw new BusinessException("分类不存在");
        c.setCategoryName(dto.getCategoryName());
        c.setIcon(dto.getIcon());
        c.setSortOrder(dto.getSortOrder());
        mapper.update(c);
    }

    public void enable(Long id) {
        mapper.updateStatus(id, 1);
    }

    public void disable(Long id) {
        mapper.updateStatus(id, 0);
    }

    @Transactional
    public void delete(Long id) {
        if (mapper.countItems(id) > 0)
            throw new BusinessException("分类已被物品引用，不能删除");
        mapper.deleteById(id);
    }
}
