package com.example.lostfound.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class HandoverAppointmentDTO {
    @NotNull(message = "预约时间不能为空")
    private LocalDateTime appointTime;
    @NotBlank(message = "预约地点不能为空")
    private String appointLocation;
}
