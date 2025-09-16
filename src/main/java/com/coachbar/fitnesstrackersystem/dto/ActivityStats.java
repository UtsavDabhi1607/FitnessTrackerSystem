package com.coachbar.fitnesstrackersystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ActivityStats {
    private final long totalActivities;
    private final long totalDurationMinutes;
    private final double totalCaloriesBurned;
}


