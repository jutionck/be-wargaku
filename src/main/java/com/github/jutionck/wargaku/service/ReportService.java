package com.github.jutionck.wargaku.service;

import com.github.jutionck.wargaku.dto.request.CreateReportRequest;
import com.github.jutionck.wargaku.dto.request.UpdateReportStatusRequest;
import com.github.jutionck.wargaku.dto.response.ReportResponse;
import com.github.jutionck.wargaku.entity.Report;
import com.github.jutionck.wargaku.entity.User;
import com.github.jutionck.wargaku.enums.ReportStatus;
import com.github.jutionck.wargaku.exceptions.ResourceNotFoundException;
import com.github.jutionck.wargaku.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportService {
    
    private final ReportRepository reportRepository;
    
    @Transactional
    public ReportResponse createReport(CreateReportRequest request, User user) {
        log.info("Creating new report by user: {}", user.getUsername());
        
        Report report = Report.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .status(ReportStatus.PENDING)
                .imageUrl(request.getImageUrl())
                .user(user)
                .build();
        
        Report savedReport = reportRepository.save(report);
        log.info("Report created successfully with ID: {}", savedReport.getId());
        
        return mapToResponse(savedReport);
    }
    
    public Page<ReportResponse> getMyReports(User user, Pageable pageable) {
        log.info("Fetching reports for user: {}", user.getUsername());
        return reportRepository.findByUser(user, pageable)
                .map(this::mapToResponse);
    }
    
    public Page<ReportResponse> getAllReports(Pageable pageable) {
        log.info("Fetching all reports");
        return reportRepository.findAll(pageable)
                .map(this::mapToResponse);
    }
    
    public Page<ReportResponse> getReportsByStatus(ReportStatus status, Pageable pageable) {
        log.info("Fetching reports with status: {}", status);
        return reportRepository.findByStatus(status, pageable)
                .map(this::mapToResponse);
    }
    
    public ReportResponse getReportById(Long id) {
        log.info("Fetching report with ID: {}", id);
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found with ID: " + id));
        return mapToResponse(report);
    }
    
    @Transactional
    public ReportResponse updateReportStatus(Long id, UpdateReportStatusRequest request) {
        log.info("Updating status for report ID: {} to {}", id, request.getStatus());
        
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found with ID: " + id));
        
        ReportStatus oldStatus = report.getStatus();
        report.setStatus(request.getStatus());
        report.setAdminNote(request.getAdminNote());
        
        Report updatedReport = reportRepository.save(report);
        
        log.info("Report ID: {} status updated from {} to {}", id, oldStatus, request.getStatus());
        
        return mapToResponse(updatedReport);
    }
    
    private ReportResponse mapToResponse(Report report) {
        return ReportResponse.builder()
                .id(report.getId())
                .title(report.getTitle())
                .description(report.getDescription())
                .category(report.getCategory())
                .status(report.getStatus())
                .imageUrl(report.getImageUrl())
                .adminNote(report.getAdminNote())
                .reportedBy(report.getUser().getUsername())
                .createdAt(report.getCreatedAt())
                .updatedAt(report.getUpdatedAt())
                .build();
    }
}
