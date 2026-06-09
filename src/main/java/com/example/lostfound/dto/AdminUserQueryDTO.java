package com.example.lostfound.dto;

import lombok.*;

@Data
@EqualsAndHashCode(callSuper = true)
public class AdminUserQueryDTO extends PageQueryDTO {
    private String keyword;
    private String role;
    private Integer status;
}
