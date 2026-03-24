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
public interface ProblemAssignmentRepository extends JpaRepository<ProblemAssignment, Long> {
    
    List<ProblemAssignment> findByVolunteerIdOrderByAssignedAtDesc(Long volunteerId);
    
    Page<ProblemAssignment> findByVolunteerIdAndStatus(Long volunteerId, 
                                                        ProblemAssignment.AssignmentStatus status, 
                                                        Pageable pageable);
    
    Page<ProblemAssignment> findByStatus(ProblemAssignment.AssignmentStatus status, Pageable pageable);
    
    @Query("SELECT pa FROM ProblemAssignment pa WHERE pa.volunteer.id = :volunteerId AND pa.status = 'COMPLETED'")
    Page<ProblemAssignment> findCompletedByVolunteer(@Param("volunteerId") Long volunteerId, Pageable pageable);
    
    Long countByStatus(ProblemAssignment.AssignmentStatus status);
    
    @Query("SELECT COUNT(pa) FROM ProblemAssignment pa WHERE pa.status = 'COMPLETED' AND pa.completedAt >= :startDate")
    Long countCompletedSince(LocalDateTime startDate);
}
