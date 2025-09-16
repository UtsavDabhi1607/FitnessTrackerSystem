package com.coachbar.fitnesstrackersystem.controller;

import com.coachbar.fitnesstrackersystem.dto.ActivityStats;
import com.coachbar.fitnesstrackersystem.enums.ActivityType;
import com.coachbar.fitnesstrackersystem.enums.IntensityLevel;
import com.coachbar.fitnesstrackersystem.model.ActivityLog;
import com.coachbar.fitnesstrackersystem.model.User;
import com.coachbar.fitnesstrackersystem.model.WorkoutPlan;
import com.coachbar.fitnesstrackersystem.service.ActivityLogService;
import com.coachbar.fitnesstrackersystem.security.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ActivityLogController.class)
@AutoConfigureMockMvc(addFilters = false) // disable security filters
class ActivityLogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ActivityLogService activityLogService;

    private ActivityLog testActivityLog;


    @MockitoBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        testActivityLog = new ActivityLog();
        testActivityLog.setId(1L);
        testActivityLog.setActivityName("Test Activity");
        testActivityLog.setActivityDate(LocalDate.of(2024, 1, 15));
        testActivityLog.setStartTime(LocalTime.of(10, 0));
        testActivityLog.setActivityType(ActivityType.RUNNING);
        testActivityLog.setIntensityLevel(IntensityLevel.MODERATE);
        testActivityLog.setDurationMinutes(60);
        testActivityLog.setCaloriesBurned(300.0);
        testActivityLog.setNotes("Test notes");
        testActivityLog.setWorkoutPlan(null);
    }

    @Test
    void getActivityLogsByUserId_ShouldReturnList() throws Exception {
        ActivityLog log = new ActivityLog();
        log.setId(1L);
        log.setActivityName("Test Activity");
        log.setActivityDate(LocalDate.now());

        when(activityLogService.getActivityLogsByUserId(1L)).thenReturn(List.of(log));

        mockMvc.perform(get("/api/activity-logs/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].activityName").value("Test Activity"));
    }

    @Test
    @WithMockUser
    void createActivityLog_WithMinimalData_ShouldReturnCreated() throws Exception {
        ActivityLog minimalLog = new ActivityLog();
        minimalLog.setActivityName("Simple Activity");
        minimalLog.setActivityDate(LocalDate.now());
        minimalLog.setStartTime(LocalTime.of(10, 0));
        minimalLog.setActivityType(ActivityType.RUNNING);

        when(activityLogService.createActivityLog(any(ActivityLog.class), anyLong()))
                .thenReturn(minimalLog);

        mockMvc.perform(post("/api/activity-logs")
                        .with(csrf())
                        .param("userId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(minimalLog)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.activityName").value("Simple Activity"))
                .andExpect(jsonPath("$.activityType").value("RUNNING"));

        verify(activityLogService).createActivityLog(any(ActivityLog.class), eq(1L));
    }

    @Test
    @WithMockUser
    void createActivityLog_WithInvalidJson_ShouldReturnBadRequest() throws Exception {
        String invalidJson = "{ \"activityName\": \"Test\", \"invalidField\": }";

        mockMvc.perform(post("/api/activity-logs")
                        .with(csrf())
                        .param("userId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void createActivityLog_WithMissingRequiredFields_ShouldReturnBadRequest() throws Exception {
        ActivityLog invalidLog = new ActivityLog();
        // Missing required fields like activityName, activityDate, etc.

        mockMvc.perform(post("/api/activity-logs")
                        .with(csrf())
                        .param("userId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidLog)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void createActivityLog_WithWorkoutPlanNotFound_ShouldReturnBadRequest() throws Exception {
        when(activityLogService.createActivityLog(any(ActivityLog.class), anyLong()))
                .thenThrow(new IllegalArgumentException("Workout plan not found"));

        mockMvc.perform(post("/api/activity-logs")
                        .with(csrf())
                        .param("userId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testActivityLog)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void createActivityLog_WithUserNotFound_ShouldReturnBadRequest() throws Exception {
        when(activityLogService.createActivityLog(any(ActivityLog.class), anyLong()))
                .thenThrow(new IllegalArgumentException("User not found"));

        mockMvc.perform(post("/api/activity-logs")
                        .with(csrf())
                        .param("userId", "999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testActivityLog)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void getActivityLogsByUserAndDate_WithInvalidDateFormat_ShouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/activity-logs/user/1/date/invalid-date"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void getActivityLogsByUserAndDateRange_WithInvalidDateRange_ShouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/activity-logs/user/1/date-range")
                        .param("startDate", "invalid-date")
                        .param("endDate", "2024-01-31"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void updateActivityLog_WithNonExistentId_ShouldReturnBadRequest() throws Exception {
        when(activityLogService.updateActivityLog(anyLong(), any(ActivityLog.class), anyLong()))
                .thenThrow(new IllegalArgumentException("Activity log not found"));

        mockMvc.perform(put("/api/activity-logs/999")
                        .with(csrf())
                        .param("userId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testActivityLog)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void updateActivityLog_WithUnauthorizedUser_ShouldReturnBadRequest() throws Exception {
        when(activityLogService.updateActivityLog(anyLong(), any(ActivityLog.class), anyLong()))
                .thenThrow(new IllegalArgumentException("Activity log does not belong to user"));

        mockMvc.perform(put("/api/activity-logs/1")
                        .with(csrf())
                        .param("userId", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testActivityLog)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void deleteActivityLog_WithUnauthorizedUser_ShouldReturnNotFound() throws Exception {
        doThrow(new IllegalArgumentException("Activity log does not belong to user"))
                .when(activityLogService).deleteActivityLog(1L, 2L);

        mockMvc.perform(delete("/api/activity-logs/1")
                        .with(csrf())
                        .param("userId", "2"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void getActivityLogsByActivityType_WithInvalidActivityType_ShouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/activity-logs/user/1/activity-type/INVALID_TYPE"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void getActivityLogsByIntensityLevel_WithInvalidIntensityLevel_ShouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/activity-logs/user/1/intensity/INVALID_INTENSITY"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void searchActivityLogsByName_WithEmptyName_ShouldReturnEmptyList() throws Exception {
        when(activityLogService.searchActivityLogsByName(1L, ""))
                .thenReturn(Arrays.asList());

        mockMvc.perform(get("/api/activity-logs/user/1/search")
                        .param("name", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(activityLogService).searchActivityLogsByName(1L, "");
    }

    @Test
    @WithMockUser
    void searchActivityLogsByName_WithSpecialCharacters_ShouldReturnList() throws Exception {
        List<ActivityLog> activityLogs = Arrays.asList(testActivityLog);
        when(activityLogService.searchActivityLogsByName(1L, "test@#$%"))
                .thenReturn(activityLogs);

        mockMvc.perform(get("/api/activity-logs/user/1/search")
                        .param("name", "test@#$%"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(activityLogService).searchActivityLogsByName(1L, "test@#$%");
    }

    @Test
    @WithMockUser
    void getActivityLogsWithMinDuration_WithNegativeDuration_ShouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/activity-logs/user/1/min-duration/-10"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void getActivityLogsWithMinDuration_WithZeroDuration_ShouldReturnList() throws Exception {
        List<ActivityLog> activityLogs = Arrays.asList(testActivityLog);
        when(activityLogService.getActivityLogsWithMinDuration(1L, 0))
                .thenReturn(activityLogs);

        mockMvc.perform(get("/api/activity-logs/user/1/min-duration/0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(activityLogService).getActivityLogsWithMinDuration(1L, 0);
    }

    @Test
    @WithMockUser
    void getActivityLogsWithMinCalories_WithNegativeCalories_ShouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/activity-logs/user/1/min-calories/-100.0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void getActivityLogsWithMinCalories_WithZeroCalories_ShouldReturnList() throws Exception {
        List<ActivityLog> activityLogs = Arrays.asList(testActivityLog);
        when(activityLogService.getActivityLogsWithMinCalories(1L, 0.0))
                .thenReturn(activityLogs);

        mockMvc.perform(get("/api/activity-logs/user/1/min-calories/0.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(activityLogService).getActivityLogsWithMinCalories(1L, 0.0);
    }

    @Test
    @WithMockUser
    void getActivityStatsForUser_WithInvalidDateRange_ShouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/activity-logs/user/1/stats")
                        .param("startDate", "invalid-date")
                        .param("endDate", "2024-01-31"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void getActivityStatsForUser_WithSameStartAndEndDate_ShouldReturnStats() throws Exception {
        ActivityStats stats = new ActivityStats(1L, 60L, 300.0);
        when(activityLogService.getActivityStatsForUser(1L, LocalDate.of(2024, 1, 15), LocalDate.of(2024, 1, 15)))
                .thenReturn(stats);

        mockMvc.perform(get("/api/activity-logs/user/1/stats")
                        .param("startDate", "2024-01-15")
                        .param("endDate", "2024-01-15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalActivities").value(1))
                .andExpect(jsonPath("$.totalDurationMinutes").value(60))
                .andExpect(jsonPath("$.totalCaloriesBurned").value(300.0));

        verify(activityLogService).getActivityStatsForUser(1L, LocalDate.of(2024, 1, 15), LocalDate.of(2024, 1, 15));
    }

    @Test
    @WithMockUser
    void getActivityLogsByUserId_WithNonExistentUser_ShouldReturnEmptyList() throws Exception {
        when(activityLogService.getActivityLogsByUserId(999L))
                .thenReturn(Arrays.asList());

        mockMvc.perform(get("/api/activity-logs/user/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(activityLogService).getActivityLogsByUserId(999L);
    }

    @Test
    @WithMockUser
    void getRecentActivityLogs_WithDefaultLimit_ShouldReturnList() throws Exception {
        List<ActivityLog> activityLogs = Arrays.asList(testActivityLog);
        when(activityLogService.getRecentActivityLogs(1L, 10))
                .thenReturn(activityLogs);

        mockMvc.perform(get("/api/activity-logs/user/1/recent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(activityLogService).getRecentActivityLogs(1L, 10);
    }

    @Test
    @WithMockUser
    void getRecentActivityLogs_WithLargeLimit_ShouldReturnList() throws Exception {
        List<ActivityLog> activityLogs = Arrays.asList(testActivityLog);
        when(activityLogService.getRecentActivityLogs(1L, 1000))
                .thenReturn(activityLogs);

        mockMvc.perform(get("/api/activity-logs/user/1/recent")
                        .param("limit", "1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(activityLogService).getRecentActivityLogs(1L, 1000);
    }

    @Test
    @WithMockUser
    void getRecentActivityLogs_WithZeroLimit_ShouldReturnList() throws Exception {
        List<ActivityLog> activityLogs = Arrays.asList();
        when(activityLogService.getRecentActivityLogs(1L, 0))
                .thenReturn(activityLogs);

        mockMvc.perform(get("/api/activity-logs/user/1/recent")
                        .param("limit", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(activityLogService).getRecentActivityLogs(1L, 0);
    }

    @Test
    @WithMockUser
    void createActivityLog_WithNullWorkoutPlan_ShouldReturnCreated() throws Exception {
        ActivityLog logWithoutWorkoutPlan = new ActivityLog();
        logWithoutWorkoutPlan.setActivityName("Test Activity");
        logWithoutWorkoutPlan.setActivityDate(LocalDate.now());
        logWithoutWorkoutPlan.setStartTime(LocalTime.of(10, 0));
        logWithoutWorkoutPlan.setActivityType(ActivityType.RUNNING);
        logWithoutWorkoutPlan.setWorkoutPlan(null);

        when(activityLogService.createActivityLog(any(ActivityLog.class), anyLong()))
                .thenReturn(logWithoutWorkoutPlan);

        mockMvc.perform(post("/api/activity-logs")
                        .with(csrf())
                        .param("userId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(logWithoutWorkoutPlan)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.activityName").value("Test Activity"));

        verify(activityLogService).createActivityLog(any(ActivityLog.class), eq(1L));
    }

    @Test
    @WithMockUser
    void updateActivityLog_WithPartialData_ShouldReturnUpdatedActivityLog() throws Exception {
        ActivityLog partialUpdate = new ActivityLog();
        partialUpdate.setActivityName("Updated Activity Name");
        partialUpdate.setNotes("Updated notes");

        when(activityLogService.updateActivityLog(anyLong(), any(ActivityLog.class), anyLong()))
                .thenReturn(testActivityLog);

        mockMvc.perform(put("/api/activity-logs/1")
                        .with(csrf())
                        .param("userId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(partialUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(activityLogService).updateActivityLog(eq(1L), any(ActivityLog.class), eq(1L));
    }

    @Test
    @WithMockUser
    void getActivityLogsByWorkoutPlan_WithNonExistentWorkoutPlan_ShouldReturnEmptyList() throws Exception {
        when(activityLogService.getActivityLogsByWorkoutPlan(999L, 1L))
                .thenReturn(Arrays.asList());

        mockMvc.perform(get("/api/activity-logs/workout-plan/999/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(activityLogService).getActivityLogsByWorkoutPlan(999L, 1L);
    }

    @Test
    @WithMockUser
    void getActivityLogsByUserAndDate_WithValidDate_ShouldReturnList() throws Exception {
        List<ActivityLog> activityLogs = Arrays.asList(testActivityLog);
        when(activityLogService.getActivityLogsByUserAndDate(1L, LocalDate.of(2024, 1, 15)))
                .thenReturn(activityLogs);

        mockMvc.perform(get("/api/activity-logs/user/1/date/2024-01-15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(activityLogService).getActivityLogsByUserAndDate(1L, LocalDate.of(2024, 1, 15));
    }

    @Test
    @WithMockUser
    void getActivityLogsByUserAndDateRange_WithValidDateRange_ShouldReturnList() throws Exception {
        List<ActivityLog> activityLogs = Arrays.asList(testActivityLog);
        when(activityLogService.getActivityLogsByUserAndDateRange(1L, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31)))
                .thenReturn(activityLogs);

        mockMvc.perform(get("/api/activity-logs/user/1/date-range")
                        .param("startDate", "2024-01-01")
                        .param("endDate", "2024-01-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(activityLogService).getActivityLogsByUserAndDateRange(1L, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31));
    }
}

