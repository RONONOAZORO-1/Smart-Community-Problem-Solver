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
public interface VolunteerProfileRepository extends JpaRepository<VolunteerProfile, Long> {
    
    Optional<VolunteerProfile> findByUserId(Long userId);
    
    Page<VolunteerProfile> findByVerifiedTrue(Pageable pageable);
    
    Page<VolunteerProfile> findByAvailabilityStatus(VolunteerProfile.AvailabilityStatus status, Pageable pageable);
    
    @Query("SELECT vp FROM VolunteerProfile vp ORDER BY vp.avgRating DESC")
    Page<VolunteerProfile> findTopRated(Pageable pageable);
    
    @Query("SELECT vp FROM VolunteerProfile vp ORDER BY vp.totalCompleted DESC")
    Page<VolunteerProfile> findMostExperienced(Pageable pageable);
    
    Long countByVerifiedTrue();
    
    Long countByVerifiedFalse();
    
    @Query("SELECT COUNT(vp) FROM VolunteerProfile vp WHERE vp.currentAssignments < vp.maxAssignments")
    Long countAvailableVolunteers();
}
