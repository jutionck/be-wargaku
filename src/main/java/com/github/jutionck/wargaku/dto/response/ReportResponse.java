package com.github.jutionck.wargaku.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.github.jutionck.wargaku.enums.ReportCategory;
import com.github.jutionck.wargaku.enums.ReportStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReportResponse {
    
    private Long id;
    private String title;
    private String description;
    private ReportCategory category;
    private ReportStatus status;
    private String imageUrl;
    private String adminNote;
    private String reportedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
