package com.cps.repository;

import com.cps.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AdminReportRepository extends JpaRepository<AdminReport, Long> {
    
    Page<AdminReport> findByGeneratedByIdOrderByGeneratedAtDesc(Long userId, Pageable pageable);
    
    Page<AdminReport> findByReportTypeOrderByGeneratedAtDesc(AdminReport.ReportType reportType, Pageable pageable);
}
