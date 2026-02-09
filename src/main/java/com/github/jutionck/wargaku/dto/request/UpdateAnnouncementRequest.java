package com.github.jutionck.wargaku.dto.request;

import com.github.jutionck.wargaku.enums.AnnouncementPriority;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateAnnouncementRequest {
    
    private String title;
    private String content;
    private AnnouncementPriority priority;
    private Boolean active;
}
