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

// ============= UserRepository =============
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

// ============= ProblemRepository =============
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
    
    @Query("SELECT p FROM Problem p WHERE MATCH(p.title, p.description) AGAINST(:keyword IN BOOLEAN MODE)")
    Page<Problem> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    Long countByStatus(Problem.Status status);
    
    Long countByCreatedAtAfterAndStatus(LocalDateTime date, Problem.Status status);
    
    @Query("SELECT COUNT(p) FROM Problem p WHERE p.status = 'RESOLVED' AND p.resolvedAt >= :startDate AND p.resolvedAt < :endDate")
    Long countResolvedBetween(LocalDateTime startDate, LocalDateTime endDate);
}

// ============= VolunteerProfileRepository =============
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

// ============= ProblemAssignmentRepository =============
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

// ============= ProblemCategoryRepository =============
@Repository
public interface ProblemCategoryRepository extends JpaRepository<ProblemCategory, Integer> {
    
    Optional<ProblemCategory> findByName(String name);
}

// ============= BadgeRepository =============
@Repository
public interface BadgeRepository extends JpaRepository<Badge, Integer> {
    
    Optional<Badge> findByName(String name);
    
    List<Badge> findByCriteriaType(Badge.CriteriaType criteriaType);
}

// ============= VolunteerSkillRepository =============
@Repository
public interface VolunteerSkillRepository extends JpaRepository<VolunteerSkill, Integer> {
    
    Optional<VolunteerSkill> findByName(String name);
}

// ============= ReviewRepository =============
@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    
    List<Review> findByProblemId(Long problemId);
    
    List<Review> findByVolunteerIdOrderByCreatedAtDesc(Long volunteerId);
    
    Page<Review> findByVolunteerIdOrderByCreatedAtDesc(Long volunteerId, Pageable pageable);
    
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.volunteer.id = :volunteerId")
    Optional<Double> getAverageRatingForVolunteer(@Param("volunteerId") Long volunteerId);
}

// ============= NotificationRepository =============
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    Page<Notification> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    Page<Notification> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    Long countByUserIdAndIsReadFalse(Long userId);
}

// ============= DisputeRepository =============
@Repository
public interface DisputeRepository extends JpaRepository<Dispute, Long> {
    
    List<Dispute> findByAssignmentId(Long assignmentId);
    
    Page<Dispute> findByStatus(Dispute.DisputeStatus status, Pageable pageable);
    
    @Query("SELECT d FROM Dispute d WHERE d.raisedBy.id = :userId OR d.resolvedBy.id = :userId")
    List<Dispute> findByUserInvolved(@Param("userId") Long userId);
}

// ============= AnalyticsRepository =============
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

// ============= AdminReportRepository =============
@Repository
public interface AdminReportRepository extends JpaRepository<AdminReport, Long> {
    
    Page<AdminReport> findByGeneratedByIdOrderByGeneratedAtDesc(Long userId, Pageable pageable);
    
    Page<AdminReport> findByReportTypeOrderByGeneratedAtDesc(AdminReport.ReportType reportType, Pageable pageable);
}
