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
public class WorkoutRecommendationRequest {

    @NotBlank(message = "Fitness goal is required")
    private String fitnessGoal;

    private String fitnessLevel; // Beginner, Intermediate, Advanced

    private Integer targetDaysPerWeek;

    private String preferredActivityType;

    private String additionalNotes;
}
