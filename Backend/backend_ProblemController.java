package com.cps.controller;

import com.cps.model.Problem;
import com.cps.service.ProblemService;
import com.cps.service.FileUploadService;
import com.cps.service.UserService;
import com.cps.util.ApiResponse;
import com.cps.util.AuthUtil;
import com.cps.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;

/**
 * ProblemController - REST API endpoints for problem management
 * Create, read, update, delete, search problems
 */
@RestController
@RequestMapping("/problems")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class ProblemController {
    
    private final ProblemService problemService;
    private final FileUploadService fileUploadService;
    private final UserService userService;
    private final AuthUtil authUtil;
    
    /**
     * Create a new problem
     * POST /problems
     * 
     * @param problem Problem data (title, description, category, etc.)
     * @param photo Problem photo (optional)
     * @return Created problem
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('COMMUNITY_MEMBER', 'VOLUNTEER', 'ADMIN')")
    public ResponseEntity<?> createProblem(
            @Valid @RequestBody ProblemCreateRequest request,
            @RequestParam(value = "photo", required = false) MultipartFile photo) {
        try {
            log.info("Creating new problem: {}", request.getTitle());
            
            // Get current user
            String userEmail = authUtil.getCurrentUserEmail();
            var user = userService.getUserByEmail(userEmail)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            
            // Create problem
            Problem problem = Problem.builder()
                    .reportedBy(user)
                    .title(request.getTitle())
                    .description(request.getDescription())
                    .severity(request.getSeverity())
                    .address(request.getAddress())
                    .latitude(request.getLatitude())
                    .longitude(request.getLongitude())
                    .build();
            
            // Handle photo upload
            if (photo != null && !photo.isEmpty()) {
                String photoUrl = fileUploadService.uploadFile(photo, "problems");
                problem.setPhotoUrl(photoUrl);
            }
            
            Problem savedProblem = problemService.createProblem(problem);
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Problem reported successfully", savedProblem));
                    
        } catch (Exception e) {
            log.error("Error creating problem", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to create problem: " + e.getMessage()));
        }
    }
    
    /**
     * Get all problems with filters
     * GET /problems?page=0&size=10&status=REPORTED&severity=HIGH&category=POTHOLE
     * 
     * @param page Page number
     * @param size Page size
     * @param status Filter by status
     * @param severity Filter by severity
     * @param category Filter by category
     * @return Paginated list of problems
     */
    @GetMapping
    @PreAuthorize("permitAll()")
    public ResponseEntity<?> getAllProblems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Problem.Status status,
            @RequestParam(required = false) Problem.Severity severity,
            @RequestParam(required = false) Integer category) {
        try {
            log.info("Fetching problems: status={}, severity={}, category={}", status, severity, category);
            
            Pageable pageable = PageRequest.of(page, size);
            Page<Problem> problems = problemService.searchProblems(status, severity, category, pageable);
            
            return ResponseEntity.ok(
                    ApiResponse.success("Problems fetched successfully", problems)
            );
            
        } catch (Exception e) {
            log.error("Error fetching problems", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to fetch problems"));
        }
    }
    
    /**
     * Get problem details by ID
     * GET /problems/{id}
     * 
     * @param id Problem ID
     * @return Problem details
     */
    @GetMapping("/{id}")
    @PreAuthorize("permitAll()")
    public ResponseEntity<?> getProblemById(@PathVariable Long id) {
        try {
            Problem problem = problemService.getProblemById(id);
            return ResponseEntity.ok(
                    ApiResponse.success("Problem fetched successfully", problem)
            );
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Problem not found"));
        } catch (Exception e) {
            log.error("Error fetching problem", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to fetch problem"));
        }
    }
    
    /**
     * Search nearby problems
     * GET /problems/search/nearby?latitude=19.1136&longitude=72.8697&radius=10
     * 
     * @param latitude User latitude
     * @param longitude User longitude
     * @param radius Search radius in km
     * @return Nearby problems
     */
    @GetMapping("/search/nearby")
    @PreAuthorize("permitAll()")
    public ResponseEntity<?> getNearbyProblems(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "10") Double radius,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            log.info("Searching nearby problems at ({}, {}) within {} km", latitude, longitude, radius);
            
            Pageable pageable = PageRequest.of(page, size);
            Page<Problem> problems = problemService.getNearbyProblems(latitude, longitude, radius, pageable);
            
            return ResponseEntity.ok(
                    ApiResponse.success("Nearby problems found", problems)
            );
            
        } catch (Exception e) {
            log.error("Error searching nearby problems", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to search nearby problems"));
        }
    }
    
    /**
     * Update problem status
     * PUT /problems/{id}/status
     * 
     * @param id Problem ID
     * @param request Status update request
     * @return Updated problem
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public ResponseEntity<?> updateProblemStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request) {
        try {
            log.info("Updating problem status: {} -> {}", id, request.getStatus());
            
            Problem updated = problemService.updateProblemStatus(id, request.getStatus());
            
            return ResponseEntity.ok(
                    ApiResponse.success("Problem status updated", updated)
            );
            
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Problem not found"));
        } catch (Exception e) {
            log.error("Error updating problem status", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to update problem status"));
        }
    }
    
    /**
     * Reject problem
     * PUT /problems/{id}/reject
     * 
     * @param id Problem ID
     * @param request Rejection request with reason
     * @return Success message
     */
    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public ResponseEntity<?> rejectProblem(
            @PathVariable Long id,
            @Valid @RequestBody RejectProblemRequest request) {
        try {
            problemService.rejectProblem(id, request.getReason());
            return ResponseEntity.ok(
                    ApiResponse.success("Problem rejected", null)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to reject problem"));
        }
    }
    
    /**
     * Delete problem
     * DELETE /problems/{id}
     * 
     * @param id Problem ID
     * @return Success message
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteProblem(@PathVariable Long id) {
        try {
            problemService.deleteProblem(id);
            return ResponseEntity.ok(
                    ApiResponse.success("Problem deleted", null)
            );
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Problem not found"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to delete problem"));
        }
    }
    
    /**
     * Get statistics
     * GET /problems/stats
     * 
     * @return Problem statistics
     */
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getStatistics() {
        try {
            var stats = problemService.getStatistics();
            return ResponseEntity.ok(
                    ApiResponse.success("Statistics fetched", stats)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to fetch statistics"));
        }
    }
    
    // Request DTOs
    @lombok.Data
    public static class ProblemCreateRequest {
        private String title;
        private String description;
        private Problem.Severity severity;
        private String address;
        private Double latitude;
        private Double longitude;
        private Integer categoryId;
    }
    
    @lombok.Data
    public static class StatusUpdateRequest {
        private Problem.Status status;
    }
    
    @lombok.Data
    public static class RejectProblemRequest {
        private String reason;
    }
}
