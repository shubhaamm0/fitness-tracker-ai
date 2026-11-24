package com.project.fitness.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkoutPlanRequest {

    @NotBlank(message = "Fitness goal is required")
    private String fitnessGoal;

    private String fitnessLevel;

    private Integer durationWeeks;

    private Integer workoutDaysPerWeek;

    private String focusArea;
}
