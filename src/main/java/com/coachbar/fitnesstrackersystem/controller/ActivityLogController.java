package com.coachbar.fitnesstrackersystem.controller;

import com.coachbar.fitnesstrackersystem.dto.ActivityStats;
import com.coachbar.fitnesstrackersystem.enums.ActivityType;
import com.coachbar.fitnesstrackersystem.enums.IntensityLevel;
import com.coachbar.fitnesstrackersystem.model.ActivityLog;
import com.coachbar.fitnesstrackersystem.service.ActivityLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/activity-logs")
@Tag(name = "Activity Log Management", description = "APIs for managing activity logs")
public class ActivityLogController {
    
    private static final Logger logger = LoggerFactory.getLogger(ActivityLogController.class);
    
    private final ActivityLogService activityLogService;
    
    @Autowired
    public ActivityLogController(ActivityLogService activityLogService) {
        this.activityLogService = activityLogService;
    }
    
    /**
     * Create a new activity log
     */
    @PostMapping
    @Operation(summary = "Create a new activity log", description = "Creates a new activity log for a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Activity log created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "User or workout plan not found")
    })
    public ResponseEntity<ActivityLog> createActivityLog(
            @Valid @RequestBody ActivityLog activityLog,
            @Parameter(description = "User ID") @RequestParam Long userId) {
        logger.info("Creating new activity log: {} for user ID: {}", activityLog.getActivityName(), userId);
        try {
            ActivityLog createdLog = activityLogService.createActivityLog(activityLog, userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdLog);
        } catch (IllegalArgumentException e) {
            logger.error("Error creating activity log: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Get activity log by ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get activity log by ID", description = "Retrieves an activity log by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Activity log found"),
            @ApiResponse(responseCode = "404", description = "Activity log not found")
    })
    public ResponseEntity<ActivityLog> getActivityLogById(@PathVariable Long id) {
        logger.debug("Fetching activity log with ID: {}", id);
        Optional<ActivityLog> activityLog = activityLogService.getActivityLogById(id);
        return activityLog.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Get activity log by ID and user ID (for security)
     */
    @GetMapping("/{id}/user/{userId}")
    @Operation(summary = "Get activity log by ID and user ID", description = "Retrieves an activity log by ID for a specific user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Activity log found"),
            @ApiResponse(responseCode = "404", description = "Activity log not found")
    })
    public ResponseEntity<ActivityLog> getActivityLogByIdAndUserId(@PathVariable Long id, @PathVariable Long userId) {
        logger.debug("Fetching activity log with ID: {} for user ID: {}", id, userId);
        Optional<ActivityLog> activityLog = activityLogService.getActivityLogByIdAndUserId(id, userId);
        return activityLog.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Get all activity logs for a user
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get activity logs by user", description = "Retrieves all activity logs for a specific user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Activity logs retrieved successfully")
    })
    public ResponseEntity<List<ActivityLog>> getActivityLogsByUserId(@PathVariable Long userId) {
        logger.debug("Fetching activity logs for user ID: {}", userId);
        List<ActivityLog> activityLogs = activityLogService.getActivityLogsByUserId(userId);
        return ResponseEntity.ok(activityLogs);
    }
    
    /**
     * Get activity logs by user and date
     */
    @GetMapping("/user/{userId}/date/{date}")
    @Operation(summary = "Get activity logs by user and date", description = "Retrieves activity logs for a specific user on a specific date")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Activity logs retrieved successfully")
    })
    public ResponseEntity<List<ActivityLog>> getActivityLogsByUserAndDate(
            @PathVariable Long userId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        logger.debug("Fetching activity logs for user ID: {} on date: {}", userId, date);
        List<ActivityLog> activityLogs = activityLogService.getActivityLogsByUserAndDate(userId, date);
        return ResponseEntity.ok(activityLogs);
    }
    
    /**
     * Get activity logs by user and date range
     */
    @GetMapping("/user/{userId}/date-range")
    @Operation(summary = "Get activity logs by user and date range", description = "Retrieves activity logs for a specific user within a date range")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Activity logs retrieved successfully")
    })
    public ResponseEntity<List<ActivityLog>> getActivityLogsByUserAndDateRange(
            @PathVariable Long userId,
            @Parameter(description = "Start date") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        logger.debug("Fetching activity logs for user ID: {} from {} to {}", userId, startDate, endDate);
        List<ActivityLog> activityLogs = activityLogService.getActivityLogsByUserAndDateRange(userId, startDate, endDate);
        return ResponseEntity.ok(activityLogs);
    }
    
    /**
     * Get activity logs by workout plan
     */
    @GetMapping("/workout-plan/{workoutPlanId}/user/{userId}")
    @Operation(summary = "Get activity logs by workout plan", description = "Retrieves activity logs for a specific workout plan and user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Activity logs retrieved successfully")
    })
    public ResponseEntity<List<ActivityLog>> getActivityLogsByWorkoutPlan(
            @PathVariable Long workoutPlanId,
            @PathVariable Long userId) {
        logger.debug("Fetching activity logs for workout plan ID: {} and user ID: {}", workoutPlanId, userId);
        List<ActivityLog> activityLogs = activityLogService.getActivityLogsByWorkoutPlan(workoutPlanId, userId);
        return ResponseEntity.ok(activityLogs);
    }
    
    /**
     * Update activity log
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update activity log", description = "Updates an existing activity log")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Activity log updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Activity log not found")
    })
    public ResponseEntity<ActivityLog> updateActivityLog(
            @PathVariable Long id,
            @Valid @RequestBody ActivityLog activityLogDetails,
            @Parameter(description = "User ID") @RequestParam Long userId) {
        logger.info("Updating activity log with ID: {} for user ID: {}", id, userId);
        try {
            ActivityLog updatedLog = activityLogService.updateActivityLog(id, activityLogDetails, userId);
            return ResponseEntity.ok(updatedLog);
        } catch (IllegalArgumentException e) {
            logger.error("Error updating activity log: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Delete activity log
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete activity log", description = "Deletes an activity log by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Activity log deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Activity log not found")
    })
    public ResponseEntity<Void> deleteActivityLog(
            @PathVariable Long id,
            @Parameter(description = "User ID") @RequestParam Long userId) {
        logger.info("Deleting activity log with ID: {} for user ID: {}", id, userId);
        try {
            activityLogService.deleteActivityLog(id, userId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            logger.error("Error deleting activity log: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Get activity logs by activity type
     */
    @GetMapping("/user/{userId}/activity-type/{activityType}")
    @Operation(summary = "Get activity logs by activity type", description = "Retrieves activity logs by activity type for a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Activity logs retrieved successfully")
    })
    public ResponseEntity<List<ActivityLog>> getActivityLogsByActivityType(
            @PathVariable Long userId,
            @PathVariable ActivityType activityType) {
        logger.debug("Fetching activity logs by activity type: {} for user ID: {}", activityType, userId);
        List<ActivityLog> activityLogs = activityLogService.getActivityLogsByActivityType(userId, activityType);
        return ResponseEntity.ok(activityLogs);
    }
    
    /**
     * Get activity logs by intensity level
     */
    @GetMapping("/user/{userId}/intensity/{intensityLevel}")
    @Operation(summary = "Get activity logs by intensity level", description = "Retrieves activity logs by intensity level for a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Activity logs retrieved successfully")
    })
    public ResponseEntity<List<ActivityLog>> getActivityLogsByIntensityLevel(
            @PathVariable Long userId,
            @PathVariable IntensityLevel intensityLevel) {
        logger.debug("Fetching activity logs by intensity level: {} for user ID: {}", intensityLevel, userId);
        List<ActivityLog> activityLogs = activityLogService.getActivityLogsByIntensityLevel(userId, intensityLevel);
        return ResponseEntity.ok(activityLogs);
    }
    
    /**
     * Search activity logs by name
     */
    @GetMapping("/user/{userId}/search")
    @Operation(summary = "Search activity logs by name", description = "Searches activity logs by name for a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Activity logs retrieved successfully")
    })
    public ResponseEntity<List<ActivityLog>> searchActivityLogsByName(
            @PathVariable Long userId,
            @Parameter(description = "Name to search for") @RequestParam String name) {
        logger.debug("Searching activity logs by name: {} for user ID: {}", name, userId);
        List<ActivityLog> activityLogs = activityLogService.searchActivityLogsByName(userId, name);
        return ResponseEntity.ok(activityLogs);
    }
    
    /**
     * Get activity logs with minimum duration
     */
    @GetMapping("/user/{userId}/min-duration/{minDuration}")
    @Operation(summary = "Get activity logs with minimum duration", description = "Retrieves activity logs with minimum duration for a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Activity logs retrieved successfully")
    })
    public ResponseEntity<List<ActivityLog>> getActivityLogsWithMinDuration(
            @PathVariable Long userId,
            @PathVariable Integer minDuration) {
        logger.debug("Fetching activity logs with minimum duration: {} for user ID: {}", minDuration, userId);
        List<ActivityLog> activityLogs = activityLogService.getActivityLogsWithMinDuration(userId, minDuration);
        return ResponseEntity.ok(activityLogs);
    }
    
    /**
     * Get activity logs with minimum calories burned
     */
    @GetMapping("/user/{userId}/min-calories/{minCalories}")
    @Operation(summary = "Get activity logs with minimum calories", description = "Retrieves activity logs with minimum calories for a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Activity logs retrieved successfully")
    })
    public ResponseEntity<List<ActivityLog>> getActivityLogsWithMinCalories(
            @PathVariable Long userId,
            @PathVariable Double minCalories) {
        logger.debug("Fetching activity logs with minimum calories: {} for user ID: {}", minCalories, userId);
        List<ActivityLog> activityLogs = activityLogService.getActivityLogsWithMinCalories(userId, minCalories);
        return ResponseEntity.ok(activityLogs);
    }
    
    /**
     * Get activity statistics for a user
     */
    @GetMapping("/user/{userId}/stats")
    @Operation(summary = "Get activity statistics", description = "Retrieves activity statistics for a user within a date range")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully")
    })
    public ResponseEntity<ActivityStats> getActivityStatsForUser(
            @PathVariable Long userId,
            @Parameter(description = "Start date") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        logger.debug("Getting activity statistics for user ID: {} from {} to {}", userId, startDate, endDate);
        try {
            ActivityStats stats = activityLogService.getActivityStatsForUser(userId, startDate, endDate);
            return ResponseEntity.ok(stats);
        } catch (IllegalArgumentException e) {
            logger.error("Error getting activity statistics: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Get recent activity logs for a user
     */
    @GetMapping("/user/{userId}/recent")
    @Operation(summary = "Get recent activity logs", description = "Retrieves recent activity logs for a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Recent activity logs retrieved successfully")
    })
    public ResponseEntity<List<ActivityLog>> getRecentActivityLogs(
            @PathVariable Long userId,
            @Parameter(description = "Number of recent logs to retrieve") @RequestParam(defaultValue = "10") int limit) {
        logger.debug("Fetching recent activity logs for user ID: {} with limit: {}", userId, limit);
        List<ActivityLog> activityLogs = activityLogService.getRecentActivityLogs(userId, limit);
        return ResponseEntity.ok(activityLogs);
    }
}
