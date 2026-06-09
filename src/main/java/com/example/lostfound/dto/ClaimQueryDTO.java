package com.example.lostfound.dto;

import lombok.*;

@Data
@EqualsAndHashCode(callSuper = true)
public class ClaimQueryDTO extends PageQueryDTO {
    private Long itemId;
    private Long applicantId;
    private String status;
}
