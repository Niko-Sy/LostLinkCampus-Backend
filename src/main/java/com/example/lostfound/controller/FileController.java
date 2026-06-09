package com.example.lostfound.controller;

import com.example.lostfound.common.Result;
import com.example.lostfound.utils.FileUtil;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/files")
public class FileController {
    private final FileUtil fileUtil;

    public FileController(FileUtil fileUtil) {
        this.fileUtil = fileUtil;
    }

    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        return Result.success(fileUtil.saveImage(file));
    }

    @PostMapping("/upload/batch")
    public Result<List<String>> batch(@RequestParam("files") MultipartFile[] files) {
        return Result.success(Arrays.stream(files).map(fileUtil::saveImage).toList());
    }
}
