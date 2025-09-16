package com.coachbar.fitnesstrackersystem.service;

import com.coachbar.fitnesstrackersystem.dto.ActivityStats;
import com.coachbar.fitnesstrackersystem.enums.ActivityType;
import com.coachbar.fitnesstrackersystem.enums.IntensityLevel;
import com.coachbar.fitnesstrackersystem.model.ActivityLog;
import com.coachbar.fitnesstrackersystem.model.User;
import com.coachbar.fitnesstrackersystem.model.WorkoutPlan;
import com.coachbar.fitnesstrackersystem.repository.ActivityLogRepository;
import com.coachbar.fitnesstrackersystem.repository.UserRepository;
import com.coachbar.fitnesstrackersystem.repository.WorkoutPlanRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ActivityLogService {
    
    private static final Logger logger = LoggerFactory.getLogger(ActivityLogService.class);
    
    private final ActivityLogRepository activityLogRepository;

    private final UserRepository userRepository;

    private final WorkoutPlanRepository workoutPlanRepository;
    
    @Autowired
    public ActivityLogService(ActivityLogRepository activityLogRepository, 
                             UserRepository userRepository, 
                             WorkoutPlanRepository workoutPlanRepository) {
        this.activityLogRepository = activityLogRepository;
        this.userRepository = userRepository;
        this.workoutPlanRepository = workoutPlanRepository;
    }
    
    public ActivityLog createActivityLog(ActivityLog activityLog, Long userId) {
        logger.info("Creating new activity log: {} for user ID: {}", activityLog.getActivityName(), userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        activityLog.setUser(user);
        
        if (activityLog.getWorkoutPlan() != null && activityLog.getWorkoutPlan().getId() != null) {
            WorkoutPlan workoutPlan = workoutPlanRepository.findById(activityLog.getWorkoutPlan().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Workout plan not found with ID: " + activityLog.getWorkoutPlan().getId()));
            
            if (!workoutPlan.getUser().getId().equals(userId)) {
                throw new IllegalArgumentException("Workout plan does not belong to user with ID: " + userId);
            }
            
            activityLog.setWorkoutPlan(workoutPlan);
        }
        
        if (activityLog.getEndTime() != null) {
            activityLog.calculateDuration();
        }
        
        ActivityLog savedLog = activityLogRepository.save(activityLog);
        logger.info("Activity log created successfully with ID: {}", savedLog.getId());
        return savedLog;
    }
    
    @Transactional(readOnly = true)
    public Optional<ActivityLog> getActivityLogById(Long id) {
        logger.debug("Fetching activity log by ID: {}", id);
        return activityLogRepository.findById(id);
    }
    
    @Transactional(readOnly = true)
    public Optional<ActivityLog> getActivityLogByIdAndUserId(Long id, Long userId) {
        logger.debug("Fetching activity log by ID: {} for user ID: {}", id, userId);
        return activityLogRepository.findById(id)
                .filter(log -> log.getUser().getId().equals(userId));
    }
    
    @Transactional(readOnly = true)
    public List<ActivityLog> getActivityLogsByUserId(Long userId) {
        logger.debug("Fetching activity logs for user ID: {}", userId);
        return activityLogRepository.findByUserId(userId);
    }
    
    @Transactional(readOnly = true)
    public List<ActivityLog> getActivityLogsByUserAndDate(Long userId, LocalDate date) {
        logger.debug("Fetching activity logs for user ID: {} on date: {}", userId, date);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        return activityLogRepository.findByUserAndActivityDate(user, date);
    }
    
    @Transactional(readOnly = true)
    public List<ActivityLog> getActivityLogsByUserAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        logger.debug("Fetching activity logs for user ID: {} from {} to {}", userId, startDate, endDate);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        return activityLogRepository.findByUserAndDateRangeOrdered(user, startDate, endDate);
    }
    
    @Transactional(readOnly = true)
    public List<ActivityLog> getActivityLogsByWorkoutPlan(Long workoutPlanId, Long userId) {
        logger.debug("Fetching activity logs for workout plan ID: {} and user ID: {}", workoutPlanId, userId);
        
        WorkoutPlan workoutPlan = workoutPlanRepository.findById(workoutPlanId)
                .orElseThrow(() -> new IllegalArgumentException("Workout plan not found with ID: " + workoutPlanId));
        
        if (!workoutPlan.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Workout plan does not belong to user with ID: " + userId);
        }
        
        return activityLogRepository.findByUserAndWorkoutPlanOrdered(workoutPlan.getUser(), workoutPlan);
    }
    
    public ActivityLog updateActivityLog(Long id, ActivityLog activityLogDetails, Long userId) {
        logger.info("Updating activity log with ID: {} for user ID: {}", id, userId);
        
        ActivityLog existingLog = activityLogRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Activity log not found with ID: " + id));
        
        if (!existingLog.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Activity log does not belong to user with ID: " + userId);
        }
        
        if (activityLogDetails.getWorkoutPlan() != null && activityLogDetails.getWorkoutPlan().getId() != null) {
            WorkoutPlan workoutPlan = workoutPlanRepository.findById(activityLogDetails.getWorkoutPlan().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Workout plan not found with ID: " + activityLogDetails.getWorkoutPlan().getId()));
            
            if (!workoutPlan.getUser().getId().equals(userId)) {
                throw new IllegalArgumentException("Workout plan does not belong to user with ID: " + userId);
            }
            
            existingLog.setWorkoutPlan(workoutPlan);
        }
        
        existingLog.setActivityName(activityLogDetails.getActivityName());
        existingLog.setNotes(activityLogDetails.getNotes());
        existingLog.setActivityDate(activityLogDetails.getActivityDate());
        existingLog.setStartTime(activityLogDetails.getStartTime());
        existingLog.setEndTime(activityLogDetails.getEndTime());
        existingLog.setCaloriesBurned(activityLogDetails.getCaloriesBurned());
        existingLog.setSets(activityLogDetails.getSets());
        existingLog.setReps(activityLogDetails.getReps());
        existingLog.setWeightKg(activityLogDetails.getWeightKg());
        existingLog.setDistanceKm(activityLogDetails.getDistanceKm());
        existingLog.setActivityType(activityLogDetails.getActivityType());
        existingLog.setIntensityLevel(activityLogDetails.getIntensityLevel());
        
        if (activityLogDetails.getEndTime() != null) {
            existingLog.calculateDuration();
        }
        
        ActivityLog updatedLog = activityLogRepository.save(existingLog);
        logger.info("Activity log updated successfully with ID: {}", updatedLog.getId());
        return updatedLog;
    }
    
    public void deleteActivityLog(Long id, Long userId) {
        logger.info("Deleting activity log with ID: {} for user ID: {}", id, userId);
        
        ActivityLog existingLog = activityLogRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Activity log not found with ID: " + id));
        
        if (!existingLog.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Activity log does not belong to user with ID: " + userId);
        }
        
        activityLogRepository.deleteById(id);
        logger.info("Activity log deleted successfully with ID: {}", id);
    }
    
    @Transactional(readOnly = true)
    public List<ActivityLog> getActivityLogsByActivityType(Long userId, ActivityType activityType) {
        logger.debug("Fetching activity logs by activity type: {} for user ID: {}", activityType, userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        return activityLogRepository.findByUserAndActivityType(user, activityType);
    }
    
    @Transactional(readOnly = true)
    public List<ActivityLog> getActivityLogsByIntensityLevel(Long userId, IntensityLevel intensityLevel) {
        logger.debug("Fetching activity logs by intensity level: {} for user ID: {}", intensityLevel, userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        return activityLogRepository.findByUserAndIntensityLevel(user, intensityLevel);
    }
    
    @Transactional(readOnly = true)
    public List<ActivityLog> searchActivityLogsByName(Long userId, String name) {
        logger.debug("Searching activity logs by name: {} for user ID: {}", name, userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        return activityLogRepository.findByUserAndActivityNameContainingIgnoreCase(user, name);
    }
    
    @Transactional(readOnly = true)
    public List<ActivityLog> getActivityLogsWithMinDuration(Long userId, Integer minDuration) {
        logger.debug("Fetching activity logs with minimum duration: {} for user ID: {}", minDuration, userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        return activityLogRepository.findByUserAndMinDuration(user, minDuration);
    }
    
    @Transactional(readOnly = true)
    public List<ActivityLog> getActivityLogsWithMinCalories(Long userId, Double minCalories) {
        logger.debug("Fetching activity logs with minimum calories: {} for user ID: {}", minCalories, userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        return activityLogRepository.findByUserAndMinCalories(user, minCalories);
    }
    
    @Transactional(readOnly = true)
    public ActivityStats getActivityStatsForUser(Long userId, LocalDate startDate, LocalDate endDate) {
        logger.debug("Getting activity statistics for user ID: {} from {} to {}", userId, startDate, endDate);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        long totalActivities = activityLogRepository.countByUserAndActivityDateBetween(user, startDate, endDate);
        Long totalDuration = activityLogRepository.getTotalDurationByUserAndDateRange(user, startDate, endDate);
        Double totalCalories = activityLogRepository.getTotalCaloriesByUserAndDateRange(user, startDate, endDate);
        
        return new ActivityStats(totalActivities, totalDuration != null ? totalDuration : 0L, 
                                totalCalories != null ? totalCalories : 0.0);
    }
    
    @Transactional(readOnly = true)
    public List<ActivityLog> getRecentActivityLogs(Long userId, int limit) {
        logger.debug("Fetching recent activity logs for user ID: {} with limit: {}", userId, limit);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        return activityLogRepository.findMostRecentByUser(user).stream()
                .limit(limit)
                .toList();
    }
}
