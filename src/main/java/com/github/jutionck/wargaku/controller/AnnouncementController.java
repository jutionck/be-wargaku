package com.github.jutionck.wargaku.controller;

import com.github.jutionck.wargaku.dto.request.CreateAnnouncementRequest;
import com.github.jutionck.wargaku.dto.request.UpdateAnnouncementRequest;
import com.github.jutionck.wargaku.entity.User;
import com.github.jutionck.wargaku.service.AnnouncementService;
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
@RequestMapping("/api/v1/announcements")
@RequiredArgsConstructor
@Tag(name = "Announcements")
public class AnnouncementController {
    
    private final AnnouncementService announcementService;
    
    @GetMapping
    @PreAuthorize("hasAnyRole('RESIDENCE', 'ADMIN')")
    public ResponseEntity<?> getActiveAnnouncements(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction) {
        
        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        
        return ResponseUtil.buildPageResponse(
                HttpStatus.OK,
                "Announcements retrieved successfully",
                announcementService.getActiveAnnouncements(pageable)
        );
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESIDENCE', 'ADMIN')")
    public ResponseEntity<?> getAnnouncementById(@PathVariable Long id) {
        return ResponseUtil.buildSingleResponse(
                HttpStatus.OK,
                "Announcement retrieved successfully",
                announcementService.getAnnouncementById(id)
        );
    }
    
    @PostMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createAnnouncement(
            @Valid @RequestBody CreateAnnouncementRequest request,
            @AuthenticationPrincipal User admin) {
        log.info("Received create announcement request from admin: {}", admin.getUsername());
        return ResponseUtil.buildSingleResponse(
                HttpStatus.CREATED,
                "Announcement created successfully",
                announcementService.createAnnouncement(request, admin)
        );
    }
    
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllAnnouncements(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction) {
        
        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        
        return ResponseUtil.buildPageResponse(
                HttpStatus.OK,
                "Announcements retrieved successfully",
                announcementService.getAllAnnouncements(pageable)
        );
    }
    
    @PutMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateAnnouncement(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAnnouncementRequest request) {
        log.info("Received update announcement request for ID: {}", id);
        return ResponseUtil.buildSingleResponse(
                HttpStatus.OK,
                "Announcement updated successfully",
                announcementService.updateAnnouncement(id, request)
        );
    }
    
    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteAnnouncement(@PathVariable Long id) {
        log.info("Received delete announcement request for ID: {}", id);
        announcementService.deleteAnnouncement(id);
        return ResponseUtil.buildSingleResponse(
                HttpStatus.OK,
                "Announcement deleted successfully",
                null
        );
    }
}
