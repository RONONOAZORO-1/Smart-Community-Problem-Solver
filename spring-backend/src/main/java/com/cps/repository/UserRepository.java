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
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByEmailAndIsActiveTrue(String email);
    
    List<User> findByRole(User.Role role);
    
    @Query(value = "SELECT * FROM users WHERE " +
           "SQRT(POWER(latitude - :lat, 2) + POWER(longitude - :lon, 2)) <= :radius " +
           "ORDER BY SQRT(POWER(latitude - :lat, 2) + POWER(longitude - :lon, 2))",
           nativeQuery = true)
    List<User> findNearbyUsers(@Param("lat") Double latitude, 
                               @Param("lon") Double longitude, 
                               @Param("radius") Double radiusInDegrees);
    
    @Query("SELECT u FROM User u ORDER BY u.points DESC")
    Page<User> findTopByPoints(Pageable pageable);
    
    @Query("SELECT u FROM User u WHERE u.role = 'VOLUNTEER' ORDER BY u.points DESC")
    Page<User> findTopVolunteers(Pageable pageable);
    
    Long countByRole(User.Role role);
    
    Long countByCreatedAtAfter(LocalDateTime date);
}
