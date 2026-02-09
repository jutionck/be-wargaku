package com.github.jutionck.wargaku.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.github.jutionck.wargaku.enums.EmergencyType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EmergencyResponse {
    
    private Long id;
    private EmergencyType type;
    private String description;
    private String location;
    private Boolean resolved;
    private String triggeredBy;
    private LocalDateTime triggeredAt;
}
