package com.coachbar.fitnesstrackersystem.service;

import com.coachbar.fitnesstrackersystem.dto.WorkoutPlanStats;
import com.coachbar.fitnesstrackersystem.enums.DifficultyLevel;
import com.coachbar.fitnesstrackersystem.enums.PlanType;
import com.coachbar.fitnesstrackersystem.model.User;
import com.coachbar.fitnesstrackersystem.model.WorkoutPlan;
import com.coachbar.fitnesstrackersystem.repository.UserRepository;
import com.coachbar.fitnesstrackersystem.repository.WorkoutPlanRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class WorkoutPlanService {
    
    private static final Logger logger = LoggerFactory.getLogger(WorkoutPlanService.class);
    
    private final WorkoutPlanRepository workoutPlanRepository;
    private final UserRepository userRepository;
    
    @Autowired
    public WorkoutPlanService(WorkoutPlanRepository workoutPlanRepository, UserRepository userRepository) {
        this.workoutPlanRepository = workoutPlanRepository;
        this.userRepository = userRepository;
    }
    
    public WorkoutPlan createWorkoutPlan(WorkoutPlan workoutPlan, Long userId) {
        logger.info("Creating new workout plan: {} for user ID: {}", workoutPlan.getPlanName(), userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        workoutPlan.setUser(user);
        
        if (workoutPlanRepository.findByUserAndPlanNameContainingIgnoreCase(user, workoutPlan.getPlanName())
                .stream().anyMatch(plan -> plan.getPlanName().equalsIgnoreCase(workoutPlan.getPlanName()))) {
            throw new IllegalArgumentException("Workout plan with name '" + workoutPlan.getPlanName() + "' already exists for this user");
        }
        
        WorkoutPlan savedPlan = workoutPlanRepository.save(workoutPlan);
        logger.info("Workout plan created successfully with ID: {}", savedPlan.getId());
        return savedPlan;
    }
    
    @Transactional(readOnly = true)
    public Optional<WorkoutPlan> getWorkoutPlanById(Long id) {
        logger.debug("Fetching workout plan by ID: {}", id);
        return workoutPlanRepository.findById(id);
    }
    
    @Transactional(readOnly = true)
    public Optional<WorkoutPlan> getWorkoutPlanByIdAndUserId(Long id, Long userId) {
        logger.debug("Fetching workout plan by ID: {} for user ID: {}", id, userId);
        return workoutPlanRepository.findById(id)
                .filter(plan -> plan.getUser().getId().equals(userId));
    }
    
    @Transactional(readOnly = true)
    public List<WorkoutPlan> getWorkoutPlansByUserId(Long userId) {
        logger.debug("Fetching workout plans for user ID: {}", userId);
        return workoutPlanRepository.findByUserId(userId);
    }
    
    @Transactional(readOnly = true)
    public List<WorkoutPlan> getActiveWorkoutPlansByUserId(Long userId) {
        logger.debug("Fetching active workout plans for user ID: {}", userId);
        return workoutPlanRepository.findByUserIdAndIsActiveTrue(userId);
    }
    
    @Transactional(readOnly = true)
    public List<WorkoutPlan> getAllWorkoutPlans() {
        logger.debug("Fetching all workout plans");
        return workoutPlanRepository.findAll();
    }
    
    public WorkoutPlan updateWorkoutPlan(Long id, WorkoutPlan workoutPlanDetails, Long userId) {
        logger.info("Updating workout plan with ID: {} for user ID: {}", id, userId);
        
        WorkoutPlan existingPlan = workoutPlanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workout plan not found with ID: " + id));
        
        if (!existingPlan.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Workout plan does not belong to user with ID: " + userId);
        }
        
        if (!existingPlan.getPlanName().equals(workoutPlanDetails.getPlanName())) {
            User user = existingPlan.getUser();
            if (workoutPlanRepository.findByUserAndPlanNameContainingIgnoreCase(user, workoutPlanDetails.getPlanName())
                    .stream().anyMatch(plan -> plan.getPlanName().equalsIgnoreCase(workoutPlanDetails.getPlanName()) && !plan.getId().equals(id))) {
                throw new IllegalArgumentException("Workout plan with name '" + workoutPlanDetails.getPlanName() + "' already exists for this user");
            }
        }
        
        existingPlan.setPlanName(workoutPlanDetails.getPlanName());
        existingPlan.setDescription(workoutPlanDetails.getDescription());
        existingPlan.setDifficultyLevel(workoutPlanDetails.getDifficultyLevel());
        existingPlan.setDurationWeeks(workoutPlanDetails.getDurationWeeks());
        existingPlan.setSessionsPerWeek(workoutPlanDetails.getSessionsPerWeek());
        existingPlan.setSessionDurationMinutes(workoutPlanDetails.getSessionDurationMinutes());
        existingPlan.setPlanType(workoutPlanDetails.getPlanType());
        existingPlan.setIsActive(workoutPlanDetails.getIsActive());
        
        WorkoutPlan updatedPlan = workoutPlanRepository.save(existingPlan);
        logger.info("Workout plan updated successfully with ID: {}", updatedPlan.getId());
        return updatedPlan;
    }
    
    public void deleteWorkoutPlan(Long id, Long userId) {
        logger.info("Deleting workout plan with ID: {} for user ID: {}", id, userId);
        
        WorkoutPlan existingPlan = workoutPlanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workout plan not found with ID: " + id));
        
        if (!existingPlan.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Workout plan does not belong to user with ID: " + userId);
        }
        
        workoutPlanRepository.deleteById(id);
        logger.info("Workout plan deleted successfully with ID: {}", id);
    }
    
    public WorkoutPlan toggleWorkoutPlanStatus(Long id, Long userId, boolean isActive) {
        logger.info("Toggling workout plan status for ID: {} to active: {} for user ID: {}", id, isActive, userId);
        
        WorkoutPlan existingPlan = workoutPlanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workout plan not found with ID: " + id));
        
        if (!existingPlan.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Workout plan does not belong to user with ID: " + userId);
        }
        
        existingPlan.setIsActive(isActive);
        WorkoutPlan updatedPlan = workoutPlanRepository.save(existingPlan);
        logger.info("Workout plan status updated successfully with ID: {}", updatedPlan.getId());
        return updatedPlan;
    }
    
    @Transactional(readOnly = true)
    public List<WorkoutPlan> getWorkoutPlansByDifficultyLevel(DifficultyLevel difficultyLevel) {
        logger.debug("Fetching workout plans by difficulty level: {}", difficultyLevel);
        return workoutPlanRepository.findByDifficultyLevel(difficultyLevel);
    }
    
    @Transactional(readOnly = true)
    public List<WorkoutPlan> getWorkoutPlansByPlanType(PlanType planType) {
        logger.debug("Fetching workout plans by plan type: {}", planType);
        return workoutPlanRepository.findByPlanType(planType);
    }
    
    @Transactional(readOnly = true)
    public List<WorkoutPlan> getWorkoutPlansByUserAndDifficultyLevel(Long userId, DifficultyLevel difficultyLevel) {
        logger.debug("Fetching workout plans by user ID: {} and difficulty level: {}", userId, difficultyLevel);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        return workoutPlanRepository.findByUserAndDifficultyLevel(user, difficultyLevel);
    }
    
    @Transactional(readOnly = true)
    public List<WorkoutPlan> getWorkoutPlansByUserAndPlanType(Long userId, PlanType planType) {
        logger.debug("Fetching workout plans by user ID: {} and plan type: {}", userId, planType);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        return workoutPlanRepository.findByUserAndPlanType(user, planType);
    }
    
    @Transactional(readOnly = true)
    public List<WorkoutPlan> searchWorkoutPlansByName(String name) {
        logger.debug("Searching workout plans by name: {}", name);
        return workoutPlanRepository.findByPlanNameContainingIgnoreCase(name);
    }
    
    @Transactional(readOnly = true)
    public List<WorkoutPlan> searchWorkoutPlansByNameForUser(Long userId, String name) {
        logger.debug("Searching workout plans by name: {} for user ID: {}", name, userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        return workoutPlanRepository.findByUserAndPlanNameContainingIgnoreCase(user, name);
    }
    
    @Transactional(readOnly = true)
    public WorkoutPlanStats getWorkoutPlanStatsForUser(Long userId) {
        logger.debug("Getting workout plan statistics for user ID: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        long totalPlans = workoutPlanRepository.countByUser(user);
        long activePlans = workoutPlanRepository.countByUserAndIsActiveTrue(user);
        
        return new WorkoutPlanStats(totalPlans, activePlans);
    }
}
