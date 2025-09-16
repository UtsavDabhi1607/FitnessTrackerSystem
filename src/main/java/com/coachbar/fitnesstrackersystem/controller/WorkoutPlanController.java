package com.coachbar.fitnesstrackersystem.controller;

import com.coachbar.fitnesstrackersystem.dto.WorkoutPlanStats;
import com.coachbar.fitnesstrackersystem.enums.DifficultyLevel;
import com.coachbar.fitnesstrackersystem.enums.PlanType;
import com.coachbar.fitnesstrackersystem.model.WorkoutPlan;
import com.coachbar.fitnesstrackersystem.service.WorkoutPlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/workout-plans")
@Tag(name = "Workout Plan Management", description = "APIs for managing workout plans")
public class WorkoutPlanController {
    
    private static final Logger logger = LoggerFactory.getLogger(WorkoutPlanController.class);
    
    private final WorkoutPlanService workoutPlanService;
    
    @Autowired
    public WorkoutPlanController(WorkoutPlanService workoutPlanService) {
        this.workoutPlanService = workoutPlanService;
    }
    
    /**
     * Create a new workout plan
     */
    @PostMapping
    @Operation(summary = "Create a new workout plan", description = "Creates a new workout plan for a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Workout plan created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "409", description = "Workout plan name already exists for user")
    })
    public ResponseEntity<WorkoutPlan> createWorkoutPlan(
            @Valid @RequestBody WorkoutPlan workoutPlan,
            @Parameter(description = "User ID") @RequestParam Long userId) {
        logger.info("Creating new workout plan: {} for user ID: {}", workoutPlan.getPlanName(), userId);
        try {
            WorkoutPlan createdPlan = workoutPlanService.createWorkoutPlan(workoutPlan, userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdPlan);
        } catch (IllegalArgumentException e) {
            logger.error("Error creating workout plan: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Get workout plan by ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get workout plan by ID", description = "Retrieves a workout plan by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Workout plan found"),
            @ApiResponse(responseCode = "404", description = "Workout plan not found")
    })
    public ResponseEntity<WorkoutPlan> getWorkoutPlanById(@PathVariable Long id) {
        logger.debug("Fetching workout plan with ID: {}", id);
        Optional<WorkoutPlan> workoutPlan = workoutPlanService.getWorkoutPlanById(id);
        return workoutPlan.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Get workout plan by ID and user ID (for security)
     */
    @GetMapping("/{id}/user/{userId}")
    @Operation(summary = "Get workout plan by ID and user ID", description = "Retrieves a workout plan by ID for a specific user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Workout plan found"),
            @ApiResponse(responseCode = "404", description = "Workout plan not found")
    })
    public ResponseEntity<WorkoutPlan> getWorkoutPlanByIdAndUserId(@PathVariable Long id, @PathVariable Long userId) {
        logger.debug("Fetching workout plan with ID: {} for user ID: {}", id, userId);
        Optional<WorkoutPlan> workoutPlan = workoutPlanService.getWorkoutPlanByIdAndUserId(id, userId);
        return workoutPlan.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Get all workout plans for a user
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get workout plans by user", description = "Retrieves all workout plans for a specific user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Workout plans retrieved successfully")
    })
    public ResponseEntity<List<WorkoutPlan>> getWorkoutPlansByUserId(@PathVariable Long userId) {
        logger.debug("Fetching workout plans for user ID: {}", userId);
        List<WorkoutPlan> workoutPlans = workoutPlanService.getWorkoutPlansByUserId(userId);
        return ResponseEntity.ok(workoutPlans);
    }
    
    /**
     * Get active workout plans for a user
     */
    @GetMapping("/user/{userId}/active")
    @Operation(summary = "Get active workout plans by user", description = "Retrieves active workout plans for a specific user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Active workout plans retrieved successfully")
    })
    public ResponseEntity<List<WorkoutPlan>> getActiveWorkoutPlansByUserId(@PathVariable Long userId) {
        logger.debug("Fetching active workout plans for user ID: {}", userId);
        List<WorkoutPlan> workoutPlans = workoutPlanService.getActiveWorkoutPlansByUserId(userId);
        return ResponseEntity.ok(workoutPlans);
    }
    
    /**
     * Get all workout plans (Admin only)
     */
    @GetMapping
    @Operation(summary = "Get all workout plans", description = "Retrieves all workout plans (Admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Workout plans retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<WorkoutPlan>> getAllWorkoutPlans() {
        logger.debug("Fetching all workout plans");
        List<WorkoutPlan> workoutPlans = workoutPlanService.getAllWorkoutPlans();
        return ResponseEntity.ok(workoutPlans);
    }
    
    /**
     * Update workout plan
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update workout plan", description = "Updates an existing workout plan")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Workout plan updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Workout plan not found"),
            @ApiResponse(responseCode = "409", description = "Workout plan name already exists for user")
    })
    public ResponseEntity<WorkoutPlan> updateWorkoutPlan(
            @PathVariable Long id,
            @Valid @RequestBody WorkoutPlan workoutPlanDetails,
            @Parameter(description = "User ID") @RequestParam Long userId) {
        logger.info("Updating workout plan with ID: {} for user ID: {}", id, userId);
        try {
            WorkoutPlan updatedPlan = workoutPlanService.updateWorkoutPlan(id, workoutPlanDetails, userId);
            return ResponseEntity.ok(updatedPlan);
        } catch (IllegalArgumentException e) {
            logger.error("Error updating workout plan: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Delete workout plan
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete workout plan", description = "Deletes a workout plan by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Workout plan deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Workout plan not found")
    })
    public ResponseEntity<Void> deleteWorkoutPlan(
            @PathVariable Long id,
            @Parameter(description = "User ID") @RequestParam Long userId) {
        logger.info("Deleting workout plan with ID: {} for user ID: {}", id, userId);
        try {
            workoutPlanService.deleteWorkoutPlan(id, userId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            logger.error("Error deleting workout plan: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Toggle workout plan status (activate/deactivate)
     */
    @PatchMapping("/{id}/toggle-status")
    @Operation(summary = "Toggle workout plan status", description = "Activates or deactivates a workout plan")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Workout plan status updated successfully"),
            @ApiResponse(responseCode = "404", description = "Workout plan not found")
    })
    public ResponseEntity<WorkoutPlan> toggleWorkoutPlanStatus(
            @PathVariable Long id,
            @Parameter(description = "User ID") @RequestParam Long userId,
            @Parameter(description = "Active status") @RequestParam Boolean isActive) {
        logger.info("Toggling workout plan status for ID: {} to active: {} for user ID: {}", id, isActive, userId);
        try {
            WorkoutPlan updatedPlan = workoutPlanService.toggleWorkoutPlanStatus(id, userId, isActive);
            return ResponseEntity.ok(updatedPlan);
        } catch (IllegalArgumentException e) {
            logger.error("Error toggling workout plan status: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Get workout plans by difficulty level
     */
    @GetMapping("/difficulty/{difficultyLevel}")
    @Operation(summary = "Get workout plans by difficulty level", description = "Retrieves workout plans by difficulty level")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Workout plans retrieved successfully")
    })
    public ResponseEntity<List<WorkoutPlan>> getWorkoutPlansByDifficultyLevel(
            @PathVariable DifficultyLevel difficultyLevel) {
        logger.debug("Fetching workout plans by difficulty level: {}", difficultyLevel);
        List<WorkoutPlan> workoutPlans = workoutPlanService.getWorkoutPlansByDifficultyLevel(difficultyLevel);
        return ResponseEntity.ok(workoutPlans);
    }
    
    /**
     * Get workout plans by plan type
     */
    @GetMapping("/type/{planType}")
    @Operation(summary = "Get workout plans by plan type", description = "Retrieves workout plans by plan type")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Workout plans retrieved successfully")
    })
    public ResponseEntity<List<WorkoutPlan>> getWorkoutPlansByPlanType(
            @PathVariable PlanType planType) {
        logger.debug("Fetching workout plans by plan type: {}", planType);
        List<WorkoutPlan> workoutPlans = workoutPlanService.getWorkoutPlansByPlanType(planType);
        return ResponseEntity.ok(workoutPlans);
    }
    
    /**
     * Get workout plans by user and difficulty level
     */
    @GetMapping("/user/{userId}/difficulty/{difficultyLevel}")
    @Operation(summary = "Get workout plans by user and difficulty level", description = "Retrieves workout plans by user and difficulty level")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Workout plans retrieved successfully")
    })
    public ResponseEntity<List<WorkoutPlan>> getWorkoutPlansByUserAndDifficultyLevel(
            @PathVariable Long userId,
            @PathVariable DifficultyLevel difficultyLevel) {
        logger.debug("Fetching workout plans by user ID: {} and difficulty level: {}", userId, difficultyLevel);
        List<WorkoutPlan> workoutPlans = workoutPlanService.getWorkoutPlansByUserAndDifficultyLevel(userId, difficultyLevel);
        return ResponseEntity.ok(workoutPlans);
    }
    
    /**
     * Get workout plans by user and plan type
     */
    @GetMapping("/user/{userId}/type/{planType}")
    @Operation(summary = "Get workout plans by user and plan type", description = "Retrieves workout plans by user and plan type")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Workout plans retrieved successfully")
    })
    public ResponseEntity<List<WorkoutPlan>> getWorkoutPlansByUserAndPlanType(
            @PathVariable Long userId,
            @PathVariable PlanType planType) {
        logger.debug("Fetching workout plans by user ID: {} and plan type: {}", userId, planType);
        List<WorkoutPlan> workoutPlans = workoutPlanService.getWorkoutPlansByUserAndPlanType(userId, planType);
        return ResponseEntity.ok(workoutPlans);
    }
    
    /**
     * Search workout plans by name
     */
    @GetMapping("/search")
    @Operation(summary = "Search workout plans by name", description = "Searches workout plans by name")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Workout plans retrieved successfully")
    })
    public ResponseEntity<List<WorkoutPlan>> searchWorkoutPlansByName(
            @Parameter(description = "Name to search for") @RequestParam String name) {
        logger.debug("Searching workout plans by name: {}", name);
        List<WorkoutPlan> workoutPlans = workoutPlanService.searchWorkoutPlansByName(name);
        return ResponseEntity.ok(workoutPlans);
    }
    
    /**
     * Search workout plans by name for a specific user
     */
    @GetMapping("/user/{userId}/search")
    @Operation(summary = "Search workout plans by name for user", description = "Searches workout plans by name for a specific user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Workout plans retrieved successfully")
    })
    public ResponseEntity<List<WorkoutPlan>> searchWorkoutPlansByNameForUser(
            @PathVariable Long userId,
            @Parameter(description = "Name to search for") @RequestParam String name) {
        logger.debug("Searching workout plans by name: {} for user ID: {}", name, userId);
        List<WorkoutPlan> workoutPlans = workoutPlanService.searchWorkoutPlansByNameForUser(userId, name);
        return ResponseEntity.ok(workoutPlans);
    }
    
    /**
     * Get workout plan statistics for a user
     */
    @GetMapping("/user/{userId}/stats")
    @Operation(summary = "Get workout plan statistics", description = "Retrieves workout plan statistics for a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully")
    })
    public ResponseEntity<WorkoutPlanStats> getWorkoutPlanStatsForUser(@PathVariable Long userId) {
        logger.debug("Getting workout plan statistics for user ID: {}", userId);
        try {
            WorkoutPlanStats stats = workoutPlanService.getWorkoutPlanStatsForUser(userId);
            return ResponseEntity.ok(stats);
        } catch (IllegalArgumentException e) {
            logger.error("Error getting workout plan statistics: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
}
