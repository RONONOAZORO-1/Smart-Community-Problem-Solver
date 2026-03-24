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
public interface ReviewRepository extends JpaRepository<Review, Long> {
    
    List<Review> findByProblemId(Long problemId);
    
    List<Review> findByVolunteerIdOrderByCreatedAtDesc(Long volunteerId);
    
    Page<Review> findByVolunteerIdOrderByCreatedAtDesc(Long volunteerId, Pageable pageable);
    
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.volunteer.id = :volunteerId")
    Optional<Double> getAverageRatingForVolunteer(@Param("volunteerId") Long volunteerId);
}
