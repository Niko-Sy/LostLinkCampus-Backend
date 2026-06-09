package com.example.lostfound.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class PageQueryDTO {
    @Min(1)
    private Integer pageNum = 1;
    @Min(1)
    @Max(100)
    private Integer pageSize = 10;

    public int getOffset() {
        return (Math.max(pageNum, 1) - 1) * Math.max(pageSize, 1);
    }
}
