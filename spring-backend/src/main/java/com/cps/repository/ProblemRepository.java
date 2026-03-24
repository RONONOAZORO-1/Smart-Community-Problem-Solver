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
public interface ProblemRepository extends JpaRepository<Problem, Long> {
    
    Page<Problem> findByStatus(Problem.Status status, Pageable pageable);
    
    Page<Problem> findBySeverity(Problem.Severity severity, Pageable pageable);
    
    Page<Problem> findByReportedByIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    Page<Problem> findByCategoryId(Integer categoryId, Pageable pageable);
    
    @Query(value = "SELECT * FROM problems WHERE " +
           "SQRT(POWER(latitude - :lat, 2) + POWER(longitude - :lon, 2)) * 111 <= :radius " +
           "ORDER BY SQRT(POWER(latitude - :lat, 2) + POWER(longitude - :lon, 2))",
           nativeQuery = true)
    Page<Problem> findNearbyProblems(@Param("lat") Double latitude, 
                                     @Param("lon") Double longitude, 
                                     @Param("radius") Double radiusInKm, 
                                     Pageable pageable);
    
    @Query("SELECT p FROM Problem p WHERE p.status = 'REPORTED' AND p.assignment IS NULL ORDER BY p.severity DESC, p.createdAt ASC")
    Page<Problem> findUnassignedProblems(Pageable pageable);
    
    @Query(value = "SELECT * FROM problems WHERE MATCH(title, description) AGAINST(:keyword IN BOOLEAN MODE)", nativeQuery = true)
    Page<Problem> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    Long countByStatus(Problem.Status status);
    
    Long countByCreatedAtAfterAndStatus(LocalDateTime date, Problem.Status status);
    
    @Query("SELECT COUNT(p) FROM Problem p WHERE p.status = 'RESOLVED' AND p.resolvedAt >= :startDate AND p.resolvedAt < :endDate")
    Long countResolvedBetween(LocalDateTime startDate, LocalDateTime endDate);
}
