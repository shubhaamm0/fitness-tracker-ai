package com.project.fitness.controller;

import com.project.fitness.dto.WorkoutPlanRequest;
import com.project.fitness.dto.WorkoutPlanResponse;
import com.project.fitness.service.WorkoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workouts")
@RequiredArgsConstructor
public class WorkoutController {

    private final WorkoutService workoutService;

    @PostMapping("/plans")
    public ResponseEntity<WorkoutPlanResponse> generatePlan(
            Authentication authentication,
            @Valid @RequestBody WorkoutPlanRequest request) {
        String userId = (String) authentication.getPrincipal();
        return ResponseEntity.ok(workoutService.generatePlan(userId, request));
    }

    @GetMapping("/plans")
    public ResponseEntity<List<WorkoutPlanResponse>> getUserPlans(Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        return ResponseEntity.ok(workoutService.getUserPlans(userId));
    }

    @GetMapping("/plans/{planId}")
    public ResponseEntity<WorkoutPlanResponse> getPlanById(
            Authentication authentication,
            @PathVariable String planId) {
        String userId = (String) authentication.getPrincipal();
        return ResponseEntity.ok(workoutService.getPlanById(userId, planId));
    }

    @DeleteMapping("/plans/{planId}")
    public ResponseEntity<Void> deletePlan(
            Authentication authentication,
            @PathVariable String planId) {
        String userId = (String) authentication.getPrincipal();
        workoutService.deletePlan(userId, planId);
        return ResponseEntity.noContent().build();
    }
}
