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
public class NutritionAdviceResponse {

    private String goal;
    private String generalGuidance;
    private List<String> mealSuggestions;
    private List<String> prePostWorkoutSnacks;
    private List<String> hydrationTips;
    private String medicalDisclaimer;
}
