package com.project.fitness.service;

import com.project.fitness.dto.WorkoutPlanRequest;
import com.project.fitness.dto.WorkoutPlanResponse;
import com.project.fitness.model.WorkoutPlan;
import com.project.fitness.repository.WorkoutPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkoutService {

    private final AiFitnessService aiFitnessService;
    private final WorkoutPlanRepository workoutPlanRepository;

    public WorkoutPlanResponse generatePlan(String userId, WorkoutPlanRequest request) {
        return aiFitnessService.generateWorkoutPlan(userId, request);
    }

    public List<WorkoutPlanResponse> getUserPlans(String userId) {
        return aiFitnessService.getUserWorkoutPlans(userId);
    }

    public WorkoutPlanResponse getPlanById(String userId, String planId) {
        WorkoutPlan plan = workoutPlanRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("Workout plan not found with id: " + planId));

        if (!plan.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized access to workout plan");
        }

        return WorkoutPlanResponse.builder()
                .id(plan.getId())
                .fitnessGoal(plan.getFitnessGoal())
                .planName(plan.getPlanName())
                .durationWeeks(plan.getDurationWeeks())
                .fitnessLevel(plan.getFitnessLevel())
                .planDetails(plan.getPlanDetails())
                .nutritionNotes(plan.getNutritionNotes())
                .disclaimer(plan.getDisclaimer())
                .createdAt(plan.getCreatedAt())
                .build();
    }

    public void deletePlan(String userId, String planId) {
        WorkoutPlan plan = workoutPlanRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("Workout plan not found with id: " + planId));

        if (!plan.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized access to workout plan");
        }

        workoutPlanRepository.delete(plan);
    }
}
