package com.project.fitness.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkoutPlanResponse {

    private String id;
    private String fitnessGoal;
    private String planName;
    private Integer durationWeeks;
    private String fitnessLevel;
    private String planDetails;
    private String nutritionNotes;
    private String disclaimer;
    private LocalDateTime createdAt;
}
