package com.project.fitness.controller;

import com.project.fitness.dto.*;
import com.project.fitness.model.FitnessChatHistory;
import com.project.fitness.service.AiFitnessService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiFitnessController {

    private final AiFitnessService aiFitnessService;

    @PostMapping("/recommendations")
    public ResponseEntity<WorkoutRecommendationResponse> getRecommendations(
            Authentication authentication,
            @Valid @RequestBody WorkoutRecommendationRequest request) {
        String userId = (String) authentication.getPrincipal();
        return ResponseEntity.ok(aiFitnessService.getWorkoutRecommendations(userId, request));
    }

    @PostMapping("/chat")
    public ResponseEntity<FitnessChatResponse> chat(
            Authentication authentication,
            @Valid @RequestBody FitnessChatRequest request) {
        String userId = (String) authentication.getPrincipal();
        return ResponseEntity.ok(aiFitnessService.chatWithAssistant(userId, request));
    }

    @GetMapping("/chat/history")
    public ResponseEntity<List<FitnessChatHistory>> getChatHistory(Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        return ResponseEntity.ok(aiFitnessService.getChatHistory(userId));
    }

    @DeleteMapping("/chat/history")
    public ResponseEntity<Void> clearChatHistory(Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        aiFitnessService.clearChatHistory(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/analysis")
    public ResponseEntity<ActivityAnalysisResponse> analyzeActivities(Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        return ResponseEntity.ok(aiFitnessService.analyzeActivities(userId));
    }

    @PostMapping("/workout-plan")
    public ResponseEntity<WorkoutPlanResponse> generateWorkoutPlan(
            Authentication authentication,
            @Valid @RequestBody WorkoutPlanRequest request) {
        String userId = (String) authentication.getPrincipal();
        return ResponseEntity.ok(aiFitnessService.generateWorkoutPlan(userId, request));
    }

    @GetMapping("/workout-plan")
    public ResponseEntity<List<WorkoutPlanResponse>> getWorkoutPlans(Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        return ResponseEntity.ok(aiFitnessService.getUserWorkoutPlans(userId));
    }

    @PostMapping("/nutrition")
    public ResponseEntity<NutritionAdviceResponse> getNutritionAdvice(
            Authentication authentication,
            @Valid @RequestBody NutritionAdviceRequest request) {
        String userId = (String) authentication.getPrincipal();
        return ResponseEntity.ok(aiFitnessService.getNutritionSuggestions(userId, request));
    }
}
