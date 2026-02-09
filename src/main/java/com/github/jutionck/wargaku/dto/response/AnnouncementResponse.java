package com.github.jutionck.wargaku.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.github.jutionck.wargaku.enums.AnnouncementPriority;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AnnouncementResponse {
    
    private Long id;
    private String title;
    private String content;
    private AnnouncementPriority priority;
    private Boolean active;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
