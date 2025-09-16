package com.coachbar.fitnesstrackersystem.service;

import com.coachbar.fitnesstrackersystem.dto.WorkoutPlanStats;
import com.coachbar.fitnesstrackersystem.enums.DifficultyLevel;
import com.coachbar.fitnesstrackersystem.enums.PlanType;
import com.coachbar.fitnesstrackersystem.model.User;
import com.coachbar.fitnesstrackersystem.model.WorkoutPlan;
import com.coachbar.fitnesstrackersystem.repository.UserRepository;
import com.coachbar.fitnesstrackersystem.repository.WorkoutPlanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WorkoutPlanServiceTest {

    @InjectMocks
    private WorkoutPlanService workoutPlanService;

    @Mock
    private WorkoutPlanRepository workoutPlanRepository;

    @Mock
    private UserRepository userRepository;

    private User testUser;
    private WorkoutPlan testPlan;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");

        testPlan = new WorkoutPlan();
        testPlan.setId(1L);
        testPlan.setPlanName("Beginner Plan");
        testPlan.setUser(testUser);
        testPlan.setDifficultyLevel(DifficultyLevel.INTERMEDIATE);
        testPlan.setPlanType(PlanType.STRENGTH_TRAINING);
        testPlan.setIsActive(true);
    }

    @Test
    void createWorkoutPlan_ShouldSavePlan_WhenUserExistsAndNameUnique() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(workoutPlanRepository.findByUserAndPlanNameContainingIgnoreCase(testUser, "Beginner Plan"))
                .thenReturn(List.of());
        when(workoutPlanRepository.save(any(WorkoutPlan.class))).thenReturn(testPlan);

        WorkoutPlan saved = workoutPlanService.createWorkoutPlan(testPlan, 1L);

        assertNotNull(saved);
        assertEquals("Beginner Plan", saved.getPlanName());
        verify(workoutPlanRepository, times(1)).save(testPlan);
    }

    @Test
    void createWorkoutPlan_ShouldThrow_WhenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> workoutPlanService.createWorkoutPlan(testPlan, 1L));

        assertEquals("User not found with ID: 1", ex.getMessage());
        verify(workoutPlanRepository, never()).save(any());
    }

    @Test
    void createWorkoutPlan_ShouldThrow_WhenDuplicatePlanNameExists() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(workoutPlanRepository.findByUserAndPlanNameContainingIgnoreCase(testUser, "Beginner Plan"))
                .thenReturn(List.of(testPlan));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> workoutPlanService.createWorkoutPlan(testPlan, 1L));

        assertEquals("Workout plan with name 'Beginner Plan' already exists for this user", ex.getMessage());
    }

    @Test
    void updateWorkoutPlan_ShouldUpdateFields_WhenValid() {
        WorkoutPlan updatedDetails = new WorkoutPlan();
        updatedDetails.setPlanName("Intermediate Plan");
        updatedDetails.setDifficultyLevel(DifficultyLevel.INTERMEDIATE);
        updatedDetails.setPlanType(PlanType.CARDIO);
        updatedDetails.setIsActive(false);

        when(workoutPlanRepository.findById(1L)).thenReturn(Optional.of(testPlan));
        when(workoutPlanRepository.findByUserAndPlanNameContainingIgnoreCase(testUser, "Intermediate Plan"))
                .thenReturn(List.of());
        when(workoutPlanRepository.save(any(WorkoutPlan.class))).thenReturn(testPlan);

        WorkoutPlan updated = workoutPlanService.updateWorkoutPlan(1L, updatedDetails, 1L);

        assertEquals("Intermediate Plan", updated.getPlanName());
        assertEquals(DifficultyLevel.INTERMEDIATE, updated.getDifficultyLevel());
        assertEquals(PlanType.CARDIO, updated.getPlanType());
        assertFalse(updated.getIsActive());
        verify(workoutPlanRepository, times(1)).save(testPlan);
    }

    @Test
    void deleteWorkoutPlan_ShouldDelete_WhenPlanBelongsToUser() {
        when(workoutPlanRepository.findById(1L)).thenReturn(Optional.of(testPlan));

        workoutPlanService.deleteWorkoutPlan(1L, 1L);

        verify(workoutPlanRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteWorkoutPlan_ShouldThrow_WhenPlanDoesNotBelongToUser() {
        User anotherUser = new User();
        anotherUser.setId(2L);
        testPlan.setUser(anotherUser);

        when(workoutPlanRepository.findById(1L)).thenReturn(Optional.of(testPlan));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> workoutPlanService.deleteWorkoutPlan(1L, 1L));

        assertEquals("Workout plan does not belong to user with ID: 1", ex.getMessage());
        verify(workoutPlanRepository, never()).deleteById(any());
    }

    @Test
    void toggleWorkoutPlanStatus_ShouldUpdateStatus() {
        when(workoutPlanRepository.findById(1L)).thenReturn(Optional.of(testPlan));
        when(workoutPlanRepository.save(any(WorkoutPlan.class))).thenReturn(testPlan);

        WorkoutPlan updated = workoutPlanService.toggleWorkoutPlanStatus(1L, 1L, false);

        assertFalse(updated.getIsActive());
        verify(workoutPlanRepository, times(1)).save(testPlan);
    }

    @Test
    void getWorkoutPlanStatsForUser_ShouldReturnCorrectCounts() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(workoutPlanRepository.countByUser(testUser)).thenReturn(5L);
        when(workoutPlanRepository.countByUserAndIsActiveTrue(testUser)).thenReturn(3L);

        WorkoutPlanStats stats = workoutPlanService.getWorkoutPlanStatsForUser(1L);

        assertEquals(5L, stats.getTotalPlans());
        assertEquals(3L, stats.getActivePlans());
    }
}
