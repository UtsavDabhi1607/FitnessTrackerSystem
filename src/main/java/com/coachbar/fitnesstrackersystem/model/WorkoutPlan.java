package com.coachbar.fitnesstrackersystem.model;

import com.coachbar.fitnesstrackersystem.enums.DifficultyLevel;
import com.coachbar.fitnesstrackersystem.enums.PlanType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "workout_plans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutPlan {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Plan name is required")
    @Size(min = 3, max = 100, message = "Plan name must be between 3 and 100 characters")
    @Column(name = "plan_name", nullable = false)
    private String planName;
    
    @Size(max = 500, message = "Description must not exceed 500 characters")
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty_level", nullable = false)
    private DifficultyLevel difficultyLevel;
    
    @Min(value = 1, message = "Duration must be at least 1 week")
    @Max(value = 52, message = "Duration must not exceed 52 weeks")
    @Column(name = "duration_weeks", nullable = false)
    private Integer durationWeeks;
    
    @Min(value = 1, message = "Sessions per week must be at least 1")
    @Max(value = 14, message = "Sessions per week must not exceed 14")
    @Column(name = "sessions_per_week", nullable = false)
    private Integer sessionsPerWeek;
    
    @Min(value = 15, message = "Session duration must be at least 15 minutes")
    @Max(value = 300, message = "Session duration must not exceed 300 minutes")
    @Column(name = "session_duration_minutes", nullable = false)
    private Integer sessionDurationMinutes;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "plan_type", nullable = false)
    private PlanType planType;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "workoutPlan", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ActivityLog> activityLogs;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

}
