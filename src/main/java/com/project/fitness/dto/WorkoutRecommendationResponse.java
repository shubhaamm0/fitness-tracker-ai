package com.project.fitness.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkoutRecommendationResponse {

    private String summary;
    private List<String> recommendedWorkouts;
    private List<String> weeklySchedule;
    private List<String> recoveryTips;
    private List<String> safetyGuidelines;
    private String disclaimer;
}
