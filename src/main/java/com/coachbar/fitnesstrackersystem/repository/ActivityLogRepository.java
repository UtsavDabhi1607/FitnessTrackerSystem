package com.coachbar.fitnesstrackersystem.repository;

import com.coachbar.fitnesstrackersystem.enums.ActivityType;
import com.coachbar.fitnesstrackersystem.enums.IntensityLevel;
import com.coachbar.fitnesstrackersystem.model.ActivityLog;
import com.coachbar.fitnesstrackersystem.model.User;
import com.coachbar.fitnesstrackersystem.model.WorkoutPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    List<ActivityLog> findByUserId(Long userId);

    List<ActivityLog> findByUserAndActivityDate(User user, LocalDate activityDate);

    List<ActivityLog> findByUserAndActivityType(User user, ActivityType activityType);

    List<ActivityLog> findByUserAndIntensityLevel(User user, IntensityLevel intensityLevel);

    @Query("SELECT a FROM ActivityLog a WHERE a.user = :user AND a.activityDate BETWEEN :startDate AND :endDate ORDER BY a.activityDate DESC, a.startTime DESC")
    List<ActivityLog> findByUserAndDateRangeOrdered(@Param("user") User user, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT a FROM ActivityLog a WHERE a.user = :user AND LOWER(a.activityName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<ActivityLog> findByUserAndActivityNameContainingIgnoreCase(@Param("user") User user, @Param("name") String name);

    @Query("SELECT a FROM ActivityLog a WHERE a.user = :user AND a.durationMinutes >= :minDuration ORDER BY a.activityDate DESC")
    List<ActivityLog> findByUserAndMinDuration(@Param("user") User user, @Param("minDuration") Integer minDuration);

    @Query("SELECT a FROM ActivityLog a WHERE a.user = :user AND a.caloriesBurned >= :minCalories ORDER BY a.activityDate DESC")
    List<ActivityLog> findByUserAndMinCalories(@Param("user") User user, @Param("minCalories") Double minCalories);

    long countByUserAndActivityDateBetween(User user, LocalDate startDate, LocalDate endDate);

    @Query("SELECT COALESCE(SUM(a.durationMinutes), 0) FROM ActivityLog a WHERE a.user = :user AND a.activityDate BETWEEN :startDate AND :endDate")
    Long getTotalDurationByUserAndDateRange(@Param("user") User user, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(a.caloriesBurned), 0) FROM ActivityLog a WHERE a.user = :user AND a.activityDate BETWEEN :startDate AND :endDate")
    Double getTotalCaloriesByUserAndDateRange(@Param("user") User user, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT a FROM ActivityLog a WHERE a.user = :user ORDER BY a.activityDate DESC, a.startTime DESC")
    List<ActivityLog> findMostRecentByUser(@Param("user") User user);

    @Query("SELECT a FROM ActivityLog a WHERE a.user = :user AND a.workoutPlan = :workoutPlan ORDER BY a.activityDate DESC, a.startTime DESC")
    List<ActivityLog> findByUserAndWorkoutPlanOrdered(@Param("user") User user, @Param("workoutPlan") WorkoutPlan workoutPlan);
}
