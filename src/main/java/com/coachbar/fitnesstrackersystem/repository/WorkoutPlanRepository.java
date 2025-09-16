package com.coachbar.fitnesstrackersystem.repository;

import com.coachbar.fitnesstrackersystem.enums.DifficultyLevel;
import com.coachbar.fitnesstrackersystem.enums.PlanType;
import com.coachbar.fitnesstrackersystem.model.User;
import com.coachbar.fitnesstrackersystem.model.WorkoutPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkoutPlanRepository extends JpaRepository<WorkoutPlan, Long> {

    List<WorkoutPlan> findByUserId(Long userId);

    List<WorkoutPlan> findByUserIdAndIsActiveTrue(Long userId);

    List<WorkoutPlan> findByDifficultyLevel(DifficultyLevel difficultyLevel);

    List<WorkoutPlan> findByPlanType(PlanType planType);

    List<WorkoutPlan> findByUserAndDifficultyLevel(User user, DifficultyLevel difficultyLevel);

    List<WorkoutPlan> findByUserAndPlanType(User user, PlanType planType);

    @Query("SELECT w FROM WorkoutPlan w WHERE LOWER(w.planName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<WorkoutPlan> findByPlanNameContainingIgnoreCase(@Param("name") String name);

    @Query("SELECT w FROM WorkoutPlan w WHERE w.user = :user AND LOWER(w.planName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<WorkoutPlan> findByUserAndPlanNameContainingIgnoreCase(@Param("user") User user, @Param("name") String name);

    long countByUser(User user);

    long countByUserAndIsActiveTrue(User user);

}
