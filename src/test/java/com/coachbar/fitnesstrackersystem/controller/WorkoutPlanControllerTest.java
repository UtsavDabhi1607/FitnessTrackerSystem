package com.coachbar.fitnesstrackersystem.controller;

import com.coachbar.fitnesstrackersystem.dto.WorkoutPlanStats;
import com.coachbar.fitnesstrackersystem.enums.DifficultyLevel;
import com.coachbar.fitnesstrackersystem.enums.PlanType;
import com.coachbar.fitnesstrackersystem.model.User;
import com.coachbar.fitnesstrackersystem.model.WorkoutPlan;
import com.coachbar.fitnesstrackersystem.service.WorkoutPlanService;
import com.coachbar.fitnesstrackersystem.security.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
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

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WorkoutPlanController.class)
@AutoConfigureMockMvc(addFilters = false) // disable security filters
class WorkoutPlanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WorkoutPlanService workoutPlanService;


    @MockitoBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    private WorkoutPlan testWorkoutPlan;
    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");

        testWorkoutPlan = new WorkoutPlan();
        testWorkoutPlan.setId(1L);
        testWorkoutPlan.setPlanName("Test Workout Plan");
        testWorkoutPlan.setDescription("Test Description");
        testWorkoutPlan.setUser(testUser);
        testWorkoutPlan.setDifficultyLevel(DifficultyLevel.INTERMEDIATE);
        testWorkoutPlan.setDurationWeeks(12);
        testWorkoutPlan.setSessionsPerWeek(4);
        testWorkoutPlan.setSessionDurationMinutes(60);
        testWorkoutPlan.setPlanType(PlanType.STRENGTH_TRAINING);
        testWorkoutPlan.setIsActive(true);
        testWorkoutPlan.setCreatedAt(LocalDateTime.now());
        testWorkoutPlan.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    @WithMockUser
    void createWorkoutPlan_ShouldReturnCreated() throws Exception {
        when(workoutPlanService.createWorkoutPlan(any(WorkoutPlan.class), anyLong()))
                .thenReturn(testWorkoutPlan);

        mockMvc.perform(post("/api/workout-plans")
                        .with(csrf())
                        .param("userId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testWorkoutPlan)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.planName").value("Test Workout Plan"))
                .andExpect(jsonPath("$.difficultyLevel").value("INTERMEDIATE"))
                .andExpect(jsonPath("$.planType").value("STRENGTH_TRAINING"));

        verify(workoutPlanService).createWorkoutPlan(any(WorkoutPlan.class), eq(1L));
    }

    @Test
    @WithMockUser
    void createWorkoutPlan_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        when(workoutPlanService.createWorkoutPlan(any(WorkoutPlan.class), anyLong()))
                .thenThrow(new IllegalArgumentException("Invalid data"));

        mockMvc.perform(post("/api/workout-plans")
                        .with(csrf())
                        .param("userId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testWorkoutPlan)))
                .andExpect(status().isBadRequest());

        verify(workoutPlanService).createWorkoutPlan(any(WorkoutPlan.class), eq(1L));
    }

    @Test
    @WithMockUser
    void getWorkoutPlanById_ShouldReturnWorkoutPlan() throws Exception {
        when(workoutPlanService.getWorkoutPlanById(1L))
                .thenReturn(Optional.of(testWorkoutPlan));

        mockMvc.perform(get("/api/workout-plans/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.planName").value("Test Workout Plan"));

        verify(workoutPlanService).getWorkoutPlanById(1L);
    }

    @Test
    @WithMockUser
    void getWorkoutPlanById_NotFound_ShouldReturnNotFound() throws Exception {
        when(workoutPlanService.getWorkoutPlanById(1L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/workout-plans/1"))
                .andExpect(status().isNotFound());

        verify(workoutPlanService).getWorkoutPlanById(1L);
    }

    @Test
    @WithMockUser
    void getWorkoutPlanByIdAndUserId_ShouldReturnWorkoutPlan() throws Exception {
        when(workoutPlanService.getWorkoutPlanByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(testWorkoutPlan));

        mockMvc.perform(get("/api/workout-plans/1/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.planName").value("Test Workout Plan"));

        verify(workoutPlanService).getWorkoutPlanByIdAndUserId(1L, 1L);
    }

    @Test
    @WithMockUser
    void getWorkoutPlansByUserId_ShouldReturnList() throws Exception {
        List<WorkoutPlan> workoutPlans = Arrays.asList(testWorkoutPlan);
        when(workoutPlanService.getWorkoutPlansByUserId(1L))
                .thenReturn(workoutPlans);

        mockMvc.perform(get("/api/workout-plans/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].planName").value("Test Workout Plan"));

        verify(workoutPlanService).getWorkoutPlansByUserId(1L);
    }

    @Test
    @WithMockUser
    void getActiveWorkoutPlansByUserId_ShouldReturnList() throws Exception {
        List<WorkoutPlan> workoutPlans = Arrays.asList(testWorkoutPlan);
        when(workoutPlanService.getActiveWorkoutPlansByUserId(1L))
                .thenReturn(workoutPlans);

        mockMvc.perform(get("/api/workout-plans/user/1/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].isActive").value(true));

        verify(workoutPlanService).getActiveWorkoutPlansByUserId(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllWorkoutPlans_AsAdmin_ShouldReturnList() throws Exception {
        List<WorkoutPlan> workoutPlans = Arrays.asList(testWorkoutPlan);
        when(workoutPlanService.getAllWorkoutPlans())
                .thenReturn(workoutPlans);

        mockMvc.perform(get("/api/workout-plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(workoutPlanService).getAllWorkoutPlans();
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllWorkoutPlans_AsUser_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/api/workout-plans"))
                .andExpect(status().isForbidden());

        verify(workoutPlanService, never()).getAllWorkoutPlans();
    }

    @Test
    @WithMockUser
    void updateWorkoutPlan_ShouldReturnUpdatedWorkoutPlan() throws Exception {
        when(workoutPlanService.updateWorkoutPlan(anyLong(), any(WorkoutPlan.class), anyLong()))
                .thenReturn(testWorkoutPlan);

        mockMvc.perform(put("/api/workout-plans/1")
                        .with(csrf())
                        .param("userId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testWorkoutPlan)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.planName").value("Test Workout Plan"));

        verify(workoutPlanService).updateWorkoutPlan(eq(1L), any(WorkoutPlan.class), eq(1L));
    }

    @Test
    @WithMockUser
    void updateWorkoutPlan_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        when(workoutPlanService.updateWorkoutPlan(anyLong(), any(WorkoutPlan.class), anyLong()))
                .thenThrow(new IllegalArgumentException("Invalid data"));

        mockMvc.perform(put("/api/workout-plans/1")
                        .with(csrf())
                        .param("userId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testWorkoutPlan)))
                .andExpect(status().isBadRequest());

        verify(workoutPlanService).updateWorkoutPlan(eq(1L), any(WorkoutPlan.class), eq(1L));
    }

    @Test
    @WithMockUser
    void deleteWorkoutPlan_ShouldReturnNoContent() throws Exception {
        doNothing().when(workoutPlanService).deleteWorkoutPlan(1L, 1L);

        mockMvc.perform(delete("/api/workout-plans/1")
                        .with(csrf())
                        .param("userId", "1"))
                .andExpect(status().isNoContent());

        verify(workoutPlanService).deleteWorkoutPlan(1L, 1L);
    }

    @Test
    @WithMockUser
    void deleteWorkoutPlan_NotFound_ShouldReturnNotFound() throws Exception {
        doThrow(new IllegalArgumentException("Workout plan not found"))
                .when(workoutPlanService).deleteWorkoutPlan(1L, 1L);

        mockMvc.perform(delete("/api/workout-plans/1")
                        .with(csrf())
                        .param("userId", "1"))
                .andExpect(status().isNotFound());

        verify(workoutPlanService).deleteWorkoutPlan(1L, 1L);
    }

    @Test
    @WithMockUser
    void toggleWorkoutPlanStatus_ShouldReturnUpdatedWorkoutPlan() throws Exception {
        when(workoutPlanService.toggleWorkoutPlanStatus(1L, 1L, true))
                .thenReturn(testWorkoutPlan);

        mockMvc.perform(patch("/api/workout-plans/1/toggle-status")
                        .with(csrf())
                        .param("userId", "1")
                        .param("isActive", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.isActive").value(true));

        verify(workoutPlanService).toggleWorkoutPlanStatus(1L, 1L, true);
    }

    @Test
    @WithMockUser
    void toggleWorkoutPlanStatus_NotFound_ShouldReturnNotFound() throws Exception {
        when(workoutPlanService.toggleWorkoutPlanStatus(1L, 1L, true))
                .thenThrow(new IllegalArgumentException("Workout plan not found"));

        mockMvc.perform(patch("/api/workout-plans/1/toggle-status")
                        .with(csrf())
                        .param("userId", "1")
                        .param("isActive", "true"))
                .andExpect(status().isNotFound());

        verify(workoutPlanService).toggleWorkoutPlanStatus(1L, 1L, true);
    }

    @Test
    @WithMockUser
    void getWorkoutPlansByDifficultyLevel_ShouldReturnList() throws Exception {
        List<WorkoutPlan> workoutPlans = Arrays.asList(testWorkoutPlan);
        when(workoutPlanService.getWorkoutPlansByDifficultyLevel(DifficultyLevel.INTERMEDIATE))
                .thenReturn(workoutPlans);

        mockMvc.perform(get("/api/workout-plans/difficulty/INTERMEDIATE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].difficultyLevel").value("INTERMEDIATE"));

        verify(workoutPlanService).getWorkoutPlansByDifficultyLevel(DifficultyLevel.INTERMEDIATE);
    }

    @Test
    @WithMockUser
    void getWorkoutPlansByPlanType_ShouldReturnList() throws Exception {
        List<WorkoutPlan> workoutPlans = Arrays.asList(testWorkoutPlan);
        when(workoutPlanService.getWorkoutPlansByPlanType(PlanType.STRENGTH_TRAINING))
                .thenReturn(workoutPlans);

        mockMvc.perform(get("/api/workout-plans/type/STRENGTH_TRAINING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].planType").value("STRENGTH_TRAINING"));

        verify(workoutPlanService).getWorkoutPlansByPlanType(PlanType.STRENGTH_TRAINING);
    }

    @Test
    @WithMockUser
    void getWorkoutPlansByUserAndDifficultyLevel_ShouldReturnList() throws Exception {
        List<WorkoutPlan> workoutPlans = Arrays.asList(testWorkoutPlan);
        when(workoutPlanService.getWorkoutPlansByUserAndDifficultyLevel(1L, DifficultyLevel.INTERMEDIATE))
                .thenReturn(workoutPlans);

        mockMvc.perform(get("/api/workout-plans/user/1/difficulty/INTERMEDIATE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(workoutPlanService).getWorkoutPlansByUserAndDifficultyLevel(1L, DifficultyLevel.INTERMEDIATE);
    }

    @Test
    @WithMockUser
    void getWorkoutPlansByUserAndPlanType_ShouldReturnList() throws Exception {
        List<WorkoutPlan> workoutPlans = Arrays.asList(testWorkoutPlan);
        when(workoutPlanService.getWorkoutPlansByUserAndPlanType(1L, PlanType.STRENGTH_TRAINING))
                .thenReturn(workoutPlans);

        mockMvc.perform(get("/api/workout-plans/user/1/type/STRENGTH_TRAINING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(workoutPlanService).getWorkoutPlansByUserAndPlanType(1L, PlanType.STRENGTH_TRAINING);
    }

    @Test
    @WithMockUser
    void searchWorkoutPlansByName_ShouldReturnList() throws Exception {
        List<WorkoutPlan> workoutPlans = Arrays.asList(testWorkoutPlan);
        when(workoutPlanService.searchWorkoutPlansByName("test"))
                .thenReturn(workoutPlans);

        mockMvc.perform(get("/api/workout-plans/search")
                        .param("name", "test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(workoutPlanService).searchWorkoutPlansByName("test");
    }

    @Test
    @WithMockUser
    void searchWorkoutPlansByNameForUser_ShouldReturnList() throws Exception {
        List<WorkoutPlan> workoutPlans = Arrays.asList(testWorkoutPlan);
        when(workoutPlanService.searchWorkoutPlansByNameForUser(1L, "test"))
                .thenReturn(workoutPlans);

        mockMvc.perform(get("/api/workout-plans/user/1/search")
                        .param("name", "test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(workoutPlanService).searchWorkoutPlansByNameForUser(1L, "test");
    }

    @Test
    @WithMockUser
    void getWorkoutPlanStatsForUser_ShouldReturnStats() throws Exception {
        WorkoutPlanStats stats = new WorkoutPlanStats(5L, 3L);
        when(workoutPlanService.getWorkoutPlanStatsForUser(1L))
                .thenReturn(stats);

        mockMvc.perform(get("/api/workout-plans/user/1/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPlans").value(5))
                .andExpect(jsonPath("$.activePlans").value(3));

        verify(workoutPlanService).getWorkoutPlanStatsForUser(1L);
    }

    @Test
    @WithMockUser
    void getWorkoutPlanStatsForUser_NotFound_ShouldReturnNotFound() throws Exception {
        when(workoutPlanService.getWorkoutPlanStatsForUser(1L))
                .thenThrow(new IllegalArgumentException("User not found"));

        mockMvc.perform(get("/api/workout-plans/user/1/stats"))
                .andExpect(status().isNotFound());

        verify(workoutPlanService).getWorkoutPlanStatsForUser(1L);
    }

    @TestConfiguration
    static class TestConfig {
        @Bean
        public ObjectMapper objectMapper() {
            return new ObjectMapper();
        }
    }
}
