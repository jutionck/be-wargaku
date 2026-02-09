package com.github.jutionck.wargaku.service;

import com.github.jutionck.wargaku.dto.request.EmergencyRequest;
import com.github.jutionck.wargaku.dto.response.EmergencyAlertMessage;
import com.github.jutionck.wargaku.dto.response.EmergencyResponse;
import com.github.jutionck.wargaku.entity.Emergency;
import com.github.jutionck.wargaku.entity.User;
import com.github.jutionck.wargaku.exceptions.ResourceNotFoundException;
import com.github.jutionck.wargaku.repository.EmergencyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmergencyService {
    
    private final EmergencyRepository emergencyRepository;
    private final SimpMessagingTemplate messagingTemplate;
    
    @Transactional
    public EmergencyResponse triggerEmergency(EmergencyRequest request, User user) {
        log.warn("EMERGENCY TRIGGERED! Type: {}, User: {}, Location: {}", 
                request.getType(), user.getUsername(), request.getLocation());
        
        Emergency emergency = Emergency.builder()
                .type(request.getType())
                .description(request.getDescription())
                .location(request.getLocation())
                .resolved(false)
                .user(user)
                .build();
        
        Emergency savedEmergency = emergencyRepository.save(emergency);
        
        EmergencyAlertMessage alertMessage = EmergencyAlertMessage.builder()
                .emergencyId(savedEmergency.getId())
                .type(savedEmergency.getType())
                .description(savedEmergency.getDescription())
                .location(savedEmergency.getLocation())
                .triggeredBy(user.getUsername())
                .triggeredAt(savedEmergency.getCreatedAt())
                .message(String.format("EMERGENCY ALERT: %s emergency at %s", 
                        savedEmergency.getType().getDisplayName(), 
                        savedEmergency.getLocation() != null ? savedEmergency.getLocation() : "Unknown location"))
                .build();
        
        messagingTemplate.convertAndSend("/topic/emergency-alerts", alertMessage);
        
        log.warn("Emergency alert broadcasted to all users. Emergency ID: {}", savedEmergency.getId());
        
        return mapToResponse(savedEmergency);
    }
    
    public Page<EmergencyResponse> getMyEmergencies(User user, Pageable pageable) {
        log.info("Fetching emergencies for user: {}", user.getUsername());
        return emergencyRepository.findByUser(user, pageable)
                .map(this::mapToResponse);
    }
    
    public Page<EmergencyResponse> getAllEmergencies(Pageable pageable) {
        log.info("Fetching all emergencies");
        return emergencyRepository.findAll(pageable)
                .map(this::mapToResponse);
    }
    
    public Page<EmergencyResponse> getUnresolvedEmergencies(Pageable pageable) {
        log.info("Fetching unresolved emergencies");
        return emergencyRepository.findByResolvedFalse(pageable)
                .map(this::mapToResponse);
    }
    
    @Transactional
    public EmergencyResponse resolveEmergency(Long id) {
        log.info("Resolving emergency with ID: {}", id);
        
        Emergency emergency = emergencyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Emergency not found with ID: " + id));
        
        emergency.setResolved(true);
        Emergency updatedEmergency = emergencyRepository.save(emergency);
        
        log.info("Emergency ID: {} marked as resolved", id);
        
        return mapToResponse(updatedEmergency);
    }
    
    private EmergencyResponse mapToResponse(Emergency emergency) {
        return EmergencyResponse.builder()
                .id(emergency.getId())
                .type(emergency.getType())
                .description(emergency.getDescription())
                .location(emergency.getLocation())
                .resolved(emergency.getResolved())
                .triggeredBy(emergency.getUser().getUsername())
                .triggeredAt(emergency.getCreatedAt())
                .build();
    }
}
