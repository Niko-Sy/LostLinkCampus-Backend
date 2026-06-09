package com.example.lostfound.dto;

import lombok.*;

@Data
@EqualsAndHashCode(callSuper = true)
public class HandoverQueryDTO extends PageQueryDTO {
    private Long userId;
    private String status;
}
