package com.example.lostfound.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class ClaimApplyDTO {
    private String applicantPhone;
    @NotBlank(message = "认领说明不能为空")
    @Size(max = 500, message = "认领说明不能超过500字")
    private String claimDesc;
    private String proofInfo;
    private LocalDateTime lostTime;
    private String lostLocation;
    private String featureDesc;
    private List<String> evidenceUrls;
}
