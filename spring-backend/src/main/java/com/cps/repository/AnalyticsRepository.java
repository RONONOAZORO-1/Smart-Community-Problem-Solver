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
public interface AnalyticsRepository extends JpaRepository<Analytics, Long> {
    
    @Query("SELECT a FROM Analytics a WHERE a.recordedAt >= :startDate AND a.recordedAt <= :endDate")
    List<Analytics> findByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query(value = "SELECT metric_type, COUNT(*) as count FROM analytics WHERE recorded_at >= :startDate GROUP BY metric_type",
           nativeQuery = true)
    List<Object[]> getMetricsByType(LocalDateTime startDate);
    
    @Query(value = "SELECT category_id, COUNT(*) as count FROM analytics WHERE metric_type = 'REPORT' AND recorded_at >= :startDate GROUP BY category_id",
           nativeQuery = true)
    List<Object[]> getProblemsByCategory(LocalDateTime startDate);
}
