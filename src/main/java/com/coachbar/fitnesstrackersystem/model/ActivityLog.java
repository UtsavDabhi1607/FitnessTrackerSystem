package com.coachbar.fitnesstrackersystem.model;

import com.coachbar.fitnesstrackersystem.enums.ActivityType;
import com.coachbar.fitnesstrackersystem.enums.IntensityLevel;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "activity_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ActivityLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workout_plan_id")
    private WorkoutPlan workoutPlan;
    
    @NotBlank(message = "Activity name is required")
    @Size(min = 3, max = 100, message = "Activity name must be between 3 and 100 characters")
    @Column(name = "activity_name", nullable = false)
    private String activityName;
    
    @Size(max = 500, message = "Notes must not exceed 500 characters")
    @Column(columnDefinition = "TEXT")
    private String notes;
    
    @NotNull(message = "Activity date is required")
    @Column(name = "activity_date", nullable = false)
    private LocalDate activityDate;
    
    @NotNull(message = "Start time is required")
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;
    
    @Column(name = "end_time")
    private LocalTime endTime;
    
    @Min(value = 1, message = "Duration must be at least 1 minute")
    @Max(value = 600, message = "Duration must not exceed 600 minutes")
    @Column(name = "duration_minutes")
    private Integer durationMinutes;
    
    @DecimalMin(value = "0.0", message = "Calories burned must be non-negative")
    @DecimalMax(value = "10000.0", message = "Calories burned must be realistic")
    @Column(name = "calories_burned")
    private Double caloriesBurned;
    
    @Min(value = 0, message = "Sets must be non-negative")
    @Max(value = 100, message = "Sets must be realistic")
    private Integer sets;
    
    @Min(value = 0, message = "Reps must be non-negative")
    @Max(value = 1000, message = "Reps must be realistic")
    private Integer reps;
    
    @DecimalMin(value = "0.0", message = "Weight must be non-negative")
    @DecimalMax(value = "1000.0", message = "Weight must be realistic")
    @Column(name = "weight_kg")
    private Double weightKg;
    
    @DecimalMin(value = "0.0", message = "Distance must be non-negative")
    @DecimalMax(value = "1000.0", message = "Distance must be realistic")
    @Column(name = "distance_km")
    private Double distanceKm;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "activity_type", nullable = false)
    private ActivityType activityType;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "intensity_level")
    private IntensityLevel intensityLevel;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // JPA lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public void calculateDuration() {
        if (startTime != null && endTime != null) {
            this.durationMinutes = (int) java.time.Duration.between(startTime, endTime).toMinutes();
        }
    }
    
    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
        calculateDuration();
    }

}
