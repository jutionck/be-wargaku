package com.github.jutionck.wargaku.entity;

import com.github.jutionck.wargaku.enums.EmergencyType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "emergencies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Emergency extends BaseEntity {
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EmergencyType type;
    
    private String description;
    
    private String location;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean resolved = false;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
