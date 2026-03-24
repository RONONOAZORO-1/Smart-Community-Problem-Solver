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
public interface DisputeRepository extends JpaRepository<Dispute, Long> {
    
    List<Dispute> findByAssignmentId(Long assignmentId);
    
    Page<Dispute> findByStatus(Dispute.DisputeStatus status, Pageable pageable);
    
    @Query("SELECT d FROM Dispute d WHERE d.raisedBy.id = :userId OR d.resolvedBy.id = :userId")
    List<Dispute> findByUserInvolved(@Param("userId") Long userId);
}
