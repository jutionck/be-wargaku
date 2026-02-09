package com.github.jutionck.wargaku.dto.request;

import com.github.jutionck.wargaku.enums.ReportStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateReportStatusRequest {
    
    @NotNull(message = "Status is required")
    private ReportStatus status;
    
    private String adminNote;
}
