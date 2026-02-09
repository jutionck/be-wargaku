package com.github.jutionck.wargaku.controller;

import com.github.jutionck.wargaku.dto.request.CreateReportRequest;
import com.github.jutionck.wargaku.dto.request.UpdateReportStatusRequest;
import com.github.jutionck.wargaku.entity.User;
import com.github.jutionck.wargaku.enums.ReportStatus;
import com.github.jutionck.wargaku.service.ReportService;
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
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@Tag(name = "Reports")
public class ReportController {
    
    private final ReportService reportService;
    
    @PostMapping
    @PreAuthorize("hasRole('RESIDENCE')")
    public ResponseEntity<?> createReport(
            @Valid @RequestBody CreateReportRequest request,
            @AuthenticationPrincipal User user) {
        log.info("Received create report request from user: {}", user.getUsername());
        return ResponseUtil.buildSingleResponse(
                HttpStatus.CREATED,
                "Report created successfully",
                reportService.createReport(request, user)
        );
    }
    
    @GetMapping("/my-reports")
    @PreAuthorize("hasRole('RESIDENCE')")
    public ResponseEntity<?> getMyReports(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction) {
        
        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        
        return ResponseUtil.buildPageResponse(
                HttpStatus.OK,
                "My reports retrieved successfully",
                reportService.getMyReports(user, pageable)
        );
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESIDENCE', 'ADMIN')")
    public ResponseEntity<?> getReportById(@PathVariable Long id) {
        return ResponseUtil.buildSingleResponse(
                HttpStatus.OK,
                "Report retrieved successfully",
                reportService.getReportById(id)
        );
    }
    
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllReports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction,
            @RequestParam(required = false) ReportStatus status) {
        
        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        
        if (status != null) {
            return ResponseUtil.buildPageResponse(
                    HttpStatus.OK,
                    "Reports retrieved successfully",
                    reportService.getReportsByStatus(status, pageable)
            );
        }
        
        return ResponseUtil.buildPageResponse(
                HttpStatus.OK,
                "Reports retrieved successfully",
                reportService.getAllReports(pageable)
        );
    }
    
    @PutMapping("/admin/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateReportStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateReportStatusRequest request) {
        log.info("Received update status request for report ID: {}", id);
        return ResponseUtil.buildSingleResponse(
                HttpStatus.OK,
                "Report status updated successfully",
                reportService.updateReportStatus(id, request)
        );
    }
}
