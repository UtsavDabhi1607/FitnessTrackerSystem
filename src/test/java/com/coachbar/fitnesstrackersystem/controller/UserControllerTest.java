package com.coachbar.fitnesstrackersystem.controller;

import com.coachbar.fitnesstrackersystem.enums.FitnessLevel;
import com.coachbar.fitnesstrackersystem.enums.Gender;
import com.coachbar.fitnesstrackersystem.enums.Role;
import com.coachbar.fitnesstrackersystem.model.User;
import com.coachbar.fitnesstrackersystem.security.JwtAuthenticationFilter;
import com.coachbar.fitnesstrackersystem.security.JwtUtil;
import com.coachbar.fitnesstrackersystem.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("password123");
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        testUser.setAge(25);
        testUser.setGender(Gender.MALE);
        testUser.setHeight(175.0);
        testUser.setWeight(70.0);
        testUser.setFitnessLevel(FitnessLevel.INTERMEDIATE);
        testUser.setRole(Role.USER);
    }

    @Test
    void createUser_Success() throws Exception {
        when(userService.createUser(any(User.class))).thenReturn(testUser);

        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUser)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.email").value("test@example.com"));

        verify(userService).createUser(any(User.class));
    }

    @Test
    void createUser_ValidationError() throws Exception {
        User invalidUser = new User();
        invalidUser.setUsername("");

        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidUser)))
                .andExpect(status().isBadRequest());

        verify(userService, never()).createUser(any(User.class));
    }

    @Test
    @WithMockUser
    void getUserById_Success() throws Exception {
        when(userService.getUserById(1L)).thenReturn(Optional.ofNullable(testUser));

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.username").value("testuser"));
    }

    @Test
    @WithMockUser
    void getUserById_NotFound() throws Exception {
        when(userService.getUserById(1L)).thenReturn(null);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllUsers_Success() throws Exception {
        when(userService.getAllUsers()).thenReturn(List.of(testUser));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("testuser"));
    }

    @Test
    @WithMockUser
    void updateUser_Success() throws Exception {
        User updated = new User();
        updated.setUsername("updateduser");
        updated.setEmail("updated@example.com");
        updated.setFirstName("Updated");

        when(userService.updateUser(eq(1L), any(User.class))).thenReturn(updated);

        mockMvc.perform(put("/api/users/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("updateduser"))
                .andExpect(jsonPath("$.email").value("updated@example.com"));
    }

    @Test
    @WithMockUser
    void deleteUser_Success() throws Exception {
        doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(delete("/api/users/1").with(csrf()))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getUsersByRole_Success() throws Exception {
        when(userService.getUsersByRole(Role.USER)).thenReturn(List.of(testUser));

        mockMvc.perform(get("/api/users/role/USER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].role").value("USER"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getUsersByFitnessLevel_Success() throws Exception {
        when(userService.getUsersByFitnessLevel(FitnessLevel.INTERMEDIATE))
                .thenReturn(List.of(testUser));

        mockMvc.perform(get("/api/users/fitness-level/INTERMEDIATE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fitnessLevel").value("INTERMEDIATE"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getUsersByAgeRange_Success() throws Exception {
        when(userService.getUsersByAgeRange(20, 30)).thenReturn(List.of(testUser));

        mockMvc.perform(get("/api/users/age-range")
                        .param("minAge", "20")
                        .param("maxAge", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].age").value(25));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getActiveUsers_Success() throws Exception {
        when(userService.getActiveUsers()).thenReturn(List.of(testUser));

        mockMvc.perform(get("/api/users/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void searchUsersByName_Success() throws Exception {
        when(userService.searchUsersByName("test")).thenReturn(List.of(testUser));

        mockMvc.perform(get("/api/users/search").param("name", "test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("Test"));
    }

    @Test
    void checkUsernameAvailability_Available() throws Exception {
        when(userService.usernameExists("newuser")).thenReturn(false);

        mockMvc.perform(get("/api/users/check-username")
                        .param("username", "newuser"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    void checkEmailAvailability_Available() throws Exception {
        when(userService.emailExists("new@example.com")).thenReturn(false);

        mockMvc.perform(get("/api/users/check-email")
                        .param("email", "new@example.com"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }
}
