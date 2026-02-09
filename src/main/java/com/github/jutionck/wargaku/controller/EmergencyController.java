package com.github.jutionck.wargaku.controller;

import com.github.jutionck.wargaku.dto.request.EmergencyRequest;
import com.github.jutionck.wargaku.entity.User;
import com.github.jutionck.wargaku.service.EmergencyService;
import com.github.jutionck.wargaku.utils.ResponseUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/emergency")
@RequiredArgsConstructor
@Tag(name = "Emergency")
public class EmergencyController {
    
    private final EmergencyService emergencyService;
    
    @PostMapping("/trigger")
    @PreAuthorize("hasRole('RESIDENCE')")
    public ResponseEntity<?> triggerEmergency(
            @Valid @RequestBody EmergencyRequest request,
            @AuthenticationPrincipal User user) {
        log.warn("Emergency trigger request received from user: {}", user.getUsername());
        return ResponseUtil.buildSingleResponse(
                HttpStatus.CREATED,
                "Emergency alert triggered successfully",
                emergencyService.triggerEmergency(request, user)
        );
    }
    
    @GetMapping("/my-emergencies")
    @PreAuthorize("hasRole('RESIDENCE')")
    public ResponseEntity<?> getMyEmergencies(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        
        return ResponseUtil.buildPageResponse(
                HttpStatus.OK,
                "My emergencies retrieved successfully",
                emergencyService.getMyEmergencies(user, pageable)
        );
    }
    
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllEmergencies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "false") boolean unresolvedOnly) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        
        if (unresolvedOnly) {
            return ResponseUtil.buildPageResponse(
                    HttpStatus.OK,
                    "Unresolved emergencies retrieved successfully",
                    emergencyService.getUnresolvedEmergencies(pageable)
            );
        }
        
        return ResponseUtil.buildPageResponse(
                HttpStatus.OK,
                "All emergencies retrieved successfully",
                emergencyService.getAllEmergencies(pageable)
        );
    }
    
    @PutMapping("/admin/{id}/resolve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> resolveEmergency(@PathVariable Long id) {
        log.info("Received resolve emergency request for ID: {}", id);
        return ResponseUtil.buildSingleResponse(
                HttpStatus.OK,
                "Emergency resolved successfully",
                emergencyService.resolveEmergency(id)
        );
    }
}
