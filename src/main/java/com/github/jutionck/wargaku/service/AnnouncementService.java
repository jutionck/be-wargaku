package com.github.jutionck.wargaku.service;

import com.github.jutionck.wargaku.dto.request.CreateAnnouncementRequest;
import com.github.jutionck.wargaku.dto.request.UpdateAnnouncementRequest;
import com.github.jutionck.wargaku.dto.response.AnnouncementResponse;
import com.github.jutionck.wargaku.entity.Announcement;
import com.github.jutionck.wargaku.entity.User;
import com.github.jutionck.wargaku.exceptions.ResourceNotFoundException;
import com.github.jutionck.wargaku.repository.AnnouncementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnnouncementService {
    
    private final AnnouncementRepository announcementRepository;
    
    @Transactional
    @CacheEvict(value = "announcements", allEntries = true)
    public AnnouncementResponse createAnnouncement(CreateAnnouncementRequest request, User admin) {
        log.info("Creating new announcement by admin: {}", admin.getUsername());
        
        Announcement announcement = Announcement.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .priority(request.getPriority())
                .active(true)
                .createdBy(admin)
                .build();
        
        Announcement savedAnnouncement = announcementRepository.save(announcement);
        log.info("Announcement created successfully with ID: {}", savedAnnouncement.getId());
        
        return mapToResponse(savedAnnouncement);
    }
    
    @Cacheable(value = "announcements", key = "#pageable.pageNumber + '-' + #pageable.pageSize")
    public Page<AnnouncementResponse> getActiveAnnouncements(Pageable pageable) {
        log.info("Fetching active announcements (cached)");
        return announcementRepository.findByActiveTrue(pageable)
                .map(this::mapToResponse);
    }
    
    public Page<AnnouncementResponse> getAllAnnouncements(Pageable pageable) {
        log.info("Fetching all announcements");
        return announcementRepository.findAll(pageable)
                .map(this::mapToResponse);
    }
    
    public AnnouncementResponse getAnnouncementById(Long id) {
        log.info("Fetching announcement with ID: {}", id);
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found with ID: " + id));
        return mapToResponse(announcement);
    }
    
    @Transactional
    @CacheEvict(value = "announcements", allEntries = true)
    public AnnouncementResponse updateAnnouncement(Long id, UpdateAnnouncementRequest request) {
        log.info("Updating announcement with ID: {}", id);
        
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found with ID: " + id));
        
        if (request.getTitle() != null) {
            announcement.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            announcement.setContent(request.getContent());
        }
        if (request.getPriority() != null) {
            announcement.setPriority(request.getPriority());
        }
        if (request.getActive() != null) {
            announcement.setActive(request.getActive());
        }
        
        Announcement updatedAnnouncement = announcementRepository.save(announcement);
        log.info("Announcement ID: {} updated successfully", id);
        
        return mapToResponse(updatedAnnouncement);
    }
    
    @Transactional
    @CacheEvict(value = "announcements", allEntries = true)
    public void deleteAnnouncement(Long id) {
        log.info("Deleting announcement with ID: {}", id);
        
        if (!announcementRepository.existsById(id)) {
            throw new ResourceNotFoundException("Announcement not found with ID: " + id);
        }
        
        announcementRepository.deleteById(id);
        log.info("Announcement ID: {} deleted successfully", id);
    }
    
    private AnnouncementResponse mapToResponse(Announcement announcement) {
        return AnnouncementResponse.builder()
                .id(announcement.getId())
                .title(announcement.getTitle())
                .content(announcement.getContent())
                .priority(announcement.getPriority())
                .active(announcement.getActive())
                .createdBy(announcement.getCreatedBy().getUsername())
                .createdAt(announcement.getCreatedAt())
                .updatedAt(announcement.getUpdatedAt())
                .build();
    }
}
