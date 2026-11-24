package com.project.fitness.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActivityAnalysisResponse {

    private Integer totalWorkouts;
    private Integer totalDurationMinutes;
    private Integer totalCaloriesBurned;
    private Double averageDurationMinutes;
    private Map<String, Integer> workoutsByType;
    private String weeklySummary;
    private String consistencyTrend;
    private List<String> realisticImprovements;
    private String motivationalInsight;
}
