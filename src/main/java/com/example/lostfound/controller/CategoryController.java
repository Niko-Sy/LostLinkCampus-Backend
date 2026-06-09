package com.example.lostfound.controller;

import com.example.lostfound.common.Result;
import com.example.lostfound.entity.ItemCategory;
import com.example.lostfound.service.CategoryService;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @GetMapping
    public Result<List<ItemCategory>> enabled() {
        return Result.success(service.enabled());
    }
}
