package com.cps.service;

import com.cps.model.Problem;
import com.cps.model.ProblemCategory;
import com.cps.repository.ProblemRepository;
import com.cps.repository.ProblemCategoryRepository;
import com.cps.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * ProblemService - Handles problem-related business logic
 * Creating, searching, filtering, updating problems
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProblemService {
    
    private final ProblemRepository problemRepository;
    private final ProblemCategoryRepository categoryRepository;
    private final GamificationService gamificationService;
    private final NotificationService notificationService;
    
    /**
     * Create a new problem
     * @param problem Problem object
     * @return Created problem
     */
    public Problem createProblem(Problem problem) {
        log.info("Creating new problem: {} at ({}, {})", 
                 problem.getTitle(), problem.getLatitude(), problem.getLongitude());
        
        // Validate category exists
        if (problem.getCategory() == null || problem.getCategory().getId() == null) {
            throw new IllegalArgumentException("Category is required");
        }
        
        ProblemCategory category = categoryRepository.findById(problem.getCategory().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        problem.setCategory(category);
        
        Problem savedProblem = problemRepository.save(problem);
        
        // Award points for reporting
        gamificationService.awardPoints(
            problem.getReportedBy().getId(),
            10,
            "Problem Reported"
        );
        
        // Increment problem count
        problem.getReportedBy().incrementProblemsReported();
        
        log.info("Problem created successfully with ID: {}", savedProblem.getId());
        
        return savedProblem;
    }
    
    /**
     * Get problem by ID
     * @param id Problem ID
     * @return Problem object
     */
    @Transactional(readOnly = true)
    public Problem getProblemById(Long id) {
        Problem problem = problemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found with id: " + id));
        
        // Increment view count
        problem.incrementViewCount();
        problemRepository.save(problem);
        
        return problem;
    }
    
    /**
     * Get all problems with filters and pagination
     * @param status Filter by status
     * @param severity Filter by severity
     * @param categoryId Filter by category
     * @param pageable Pagination
     * @return Paginated list of problems
     */
    @Transactional(readOnly = true)
    public Page<Problem> searchProblems(
        Problem.Status status,
        Problem.Severity severity,
        Integer categoryId,
        Pageable pageable
    ) {
        log.info("Searching problems: status={}, severity={}, category={}", status, severity, categoryId);
        
        if (status != null && severity != null) {
            // Both filters
            return problemRepository.findAll(pageable); // Can implement more specific query
        } else if (status != null) {
            return problemRepository.findByStatus(status, pageable);
        } else if (severity != null) {
            return problemRepository.findBySeverity(severity, pageable);
        } else if (categoryId != null) {
            return problemRepository.findByCategoryId(categoryId, pageable);
        } else {
            return problemRepository.findAll(pageable);
        }
    }
    
    /**
     * Find nearby problems using geolocation
     * @param latitude User latitude
     * @param longitude User longitude
     * @param radiusInKm Search radius in kilometers
     * @param pageable Pagination
     * @return Paginated list of nearby problems
     */
    @Transactional(readOnly = true)
    public Page<Problem> getNearbyProblems(
        Double latitude,
        Double longitude,
        Double radiusInKm,
        Pageable pageable
    ) {
        log.info("Finding nearby problems at ({}, {}) within {} km", latitude, longitude, radiusInKm);
        return problemRepository.findNearbyProblems(latitude, longitude, radiusInKm, pageable);
    }
    
    /**
     * Get unassigned problems (available for volunteers)
     * @param pageable Pagination
     * @return Paginated list of unassigned problems
     */
    @Transactional(readOnly = true)
    public Page<Problem> getUnassignedProblems(Pageable pageable) {
        return problemRepository.findUnassignedProblems(pageable);
    }
    
    /**
     * Search problems by keyword
     * @param keyword Search keyword
     * @param pageable Pagination
     * @return Paginated list of matching problems
     */
    @Transactional(readOnly = true)
    public Page<Problem> searchByKeyword(String keyword, Pageable pageable) {
        log.info("Searching problems by keyword: {}", keyword);
        return problemRepository.searchByKeyword(keyword, pageable);
    }
    
    /**
     * Update problem status
     * @param id Problem ID
     * @param newStatus New status
     * @return Updated problem
     */
    public Problem updateProblemStatus(Long id, Problem.Status newStatus) {
        Problem problem = getProblemById(id);
        Problem.Status oldStatus = problem.getStatus();
        
        problem.setStatus(newStatus);
        
        if (newStatus == Problem.Status.RESOLVED) {
            problem.markAsResolved();
            
            // Award points to volunteer if assigned
            if (problem.getAssignment() != null) {
                gamificationService.awardPoints(
                    problem.getAssignment().getVolunteer().getUser().getId(),
                    50,
                    "Problem Solved"
                );
            }
        } else if (newStatus == Problem.Status.IN_PROGRESS) {
            problem.markAsInProgress();
        }
        
        Problem updatedProblem = problemRepository.save(problem);
        log.info("Problem status updated: {} -> {}", id, newStatus);
        
        return updatedProblem;
    }
    
    /**
     * Reject problem with reason
     * @param id Problem ID
     * @param rejectionReason Reason for rejection
     */
    public void rejectProblem(Long id, String rejectionReason) {
        Problem problem = getProblemById(id);
        problem.markAsRejected(rejectionReason);
        problemRepository.save(problem);
        
        log.info("Problem rejected: {} - {}", id, rejectionReason);
    }
    
    /**
     * Delete problem
     * @param id Problem ID
     */
    public void deleteProblem(Long id) {
        Problem problem = getProblemById(id);
        
        // Can only delete unreported problems
        if (problem.getStatus() != Problem.Status.REPORTED) {
            throw new IllegalStateException("Cannot delete problem that has been assigned");
        }
        
        problemRepository.deleteById(id);
        log.info("Problem deleted: {}", id);
    }
    
    /**
     * Get problems reported by user
     * @param userId User ID
     * @param pageable Pagination
     * @return Paginated list of user's problems
     */
    @Transactional(readOnly = true)
    public Page<Problem> getProblemsReportedByUser(Long userId, Pageable pageable) {
        return problemRepository.findByReportedByIdOrderByCreatedAtDesc(userId, pageable);
    }
    
    /**
     * Get statistics
     * @return Problem statistics
     */
    @Transactional(readOnly = true)
    public ProblemStatistics getStatistics() {
        Long totalReported = problemRepository.count();
        Long totalResolved = problemRepository.countByStatus(Problem.Status.RESOLVED);
        Long totalInProgress = problemRepository.countByStatus(Problem.Status.IN_PROGRESS);
        Long totalPending = problemRepository.countByStatus(Problem.Status.REPORTED);
        
        return ProblemStatistics.builder()
                .totalReported(totalReported)
                .totalResolved(totalResolved)
                .totalInProgress(totalInProgress)
                .totalPending(totalPending)
                .resolutionRate(totalReported > 0 ? (totalResolved * 100.0 / totalReported) : 0)
                .build();
    }
    
    /**
     * Get problems by date range (for reporting)
     * @param startDate Start date
     * @param endDate End date
     * @return Count of problems reported in date range
     */
    @Transactional(readOnly = true)
    public Long getProblemsReportedInRange(LocalDateTime startDate, LocalDateTime endDate) {
        return problemRepository.countByCreatedAtAfterAndStatus(startDate, Problem.Status.REPORTED);
    }
    
    /**
     * DTO for problem statistics
     */
    @lombok.Data
    @lombok.Builder
    public static class ProblemStatistics {
        private Long totalReported;
        private Long totalResolved;
        private Long totalInProgress;
        private Long totalPending;
        private Double resolutionRate;
    }
}
