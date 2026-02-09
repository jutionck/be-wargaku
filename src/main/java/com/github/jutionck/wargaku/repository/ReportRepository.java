package com.github.jutionck.wargaku.repository;

import com.github.jutionck.wargaku.entity.Report;
import com.github.jutionck.wargaku.entity.User;
import com.github.jutionck.wargaku.enums.ReportStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {
    Page<Report> findByUser(User user, Pageable pageable);
    Page<Report> findByStatus(ReportStatus status, Pageable pageable);
}
