package com.coachbar.fitnesstrackersystem.service;

import com.coachbar.fitnesstrackersystem.enums.ActivityType;
import com.coachbar.fitnesstrackersystem.enums.IntensityLevel;
import com.coachbar.fitnesstrackersystem.model.ActivityLog;
import com.coachbar.fitnesstrackersystem.model.User;
import com.coachbar.fitnesstrackersystem.model.WorkoutPlan;
import com.coachbar.fitnesstrackersystem.repository.ActivityLogRepository;
import com.coachbar.fitnesstrackersystem.repository.UserRepository;
import com.coachbar.fitnesstrackersystem.repository.WorkoutPlanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ActivityLogServiceTest {

    @InjectMocks
    private ActivityLogService activityLogService;

    @Mock
    private ActivityLogRepository activityLogRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private WorkoutPlanRepository workoutPlanRepository;

    private User testUser;
    private WorkoutPlan testPlan;
    private ActivityLog testActivityLog;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");

        testPlan = new WorkoutPlan();
        testPlan.setId(1L);
        testPlan.setUser(testUser);

        testActivityLog = new ActivityLog();
        testActivityLog.setId(1L);
        testActivityLog.setActivityName("Running");
        testActivityLog.setUser(testUser);
        testActivityLog.setWorkoutPlan(testPlan);
        testActivityLog.setActivityDate(LocalDate.now());
        testActivityLog.setStartTime(LocalTime.from(LocalDateTime.now()));
        testActivityLog.setEndTime(LocalTime.from(LocalDateTime.now().plusMinutes(30)));
        testActivityLog.setActivityType(ActivityType.CARDIO);
        testActivityLog.setIntensityLevel(IntensityLevel.MODERATE);
    }

    @Test
    void createActivityLog_ShouldSaveLog_WhenUserAndWorkoutPlanExist() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(workoutPlanRepository.findById(1L)).thenReturn(Optional.of(testPlan));
        when(activityLogRepository.save(any(ActivityLog.class))).thenReturn(testActivityLog);

        ActivityLog saved = activityLogService.createActivityLog(testActivityLog, 1L);

        assertNotNull(saved);
        assertEquals("Running", saved.getActivityName());
        verify(activityLogRepository, times(1)).save(testActivityLog);
    }

    @Test
    void createActivityLog_ShouldThrow_WhenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> activityLogService.createActivityLog(testActivityLog, 1L));

        assertEquals("User not found with ID: 1", ex.getMessage());
        verify(activityLogRepository, never()).save(any());
    }

    @Test
    void createActivityLog_ShouldThrow_WhenWorkoutPlanDoesNotBelongToUser() {
        User anotherUser = new User();
        anotherUser.setId(2L);
        testPlan.setUser(anotherUser);

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(workoutPlanRepository.findById(1L)).thenReturn(Optional.of(testPlan));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> activityLogService.createActivityLog(testActivityLog, 1L));

        assertEquals("Workout plan does not belong to user with ID: 1", ex.getMessage());
    }

    @Test
    void getActivityLogsByUserId_ShouldReturnLogs() {
        when(activityLogRepository.findByUserId(1L)).thenReturn(List.of(testActivityLog));

        List<ActivityLog> logs = activityLogService.getActivityLogsByUserId(1L);

        assertEquals(1, logs.size());
        assertEquals("Running", logs.get(0).getActivityName());
    }

    @Test
    void updateActivityLog_ShouldUpdateFields_WhenValid() {
        when(activityLogRepository.findById(1L)).thenReturn(Optional.of(testActivityLog));
        when(workoutPlanRepository.findById(1L)).thenReturn(Optional.of(testPlan));
        when(activityLogRepository.save(any(ActivityLog.class))).thenReturn(testActivityLog);

        ActivityLog updatedDetails = new ActivityLog();
        updatedDetails.setActivityName("Swimming");
        updatedDetails.setWorkoutPlan(testPlan);
        updatedDetails.setEndTime(LocalTime.from(LocalDateTime.now().plusMinutes(45)));

        ActivityLog updated = activityLogService.updateActivityLog(1L, updatedDetails, 1L);

        assertEquals("Swimming", updated.getActivityName());
        verify(activityLogRepository, times(1)).save(testActivityLog);
    }

    @Test
    void deleteActivityLog_ShouldDelete_WhenExists() {
        when(activityLogRepository.findById(1L)).thenReturn(Optional.of(testActivityLog));

        activityLogService.deleteActivityLog(1L, 1L);

        verify(activityLogRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteActivityLog_ShouldThrow_WhenLogDoesNotBelongToUser() {
        User anotherUser = new User();
        anotherUser.setId(2L);
        testActivityLog.setUser(anotherUser);

        when(activityLogRepository.findById(1L)).thenReturn(Optional.of(testActivityLog));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> activityLogService.deleteActivityLog(1L, 1L));

        assertEquals("Activity log does not belong to user with ID: 1", ex.getMessage());
        verify(activityLogRepository, never()).deleteById(any());
    }
}
