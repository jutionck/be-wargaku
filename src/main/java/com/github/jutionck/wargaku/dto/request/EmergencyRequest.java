package com.github.jutionck.wargaku.dto.request;

import com.github.jutionck.wargaku.enums.EmergencyType;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmergencyRequest {
    
    @NotNull(message = "Emergency type is required")
    private EmergencyType type;
    
    private String description;
    
    private String location;
}
