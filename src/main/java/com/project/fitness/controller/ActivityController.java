package com.project.fitness.controller;

import com.project.fitness.dto.ActivityRequest;
import com.project.fitness.dto.ActivityResponse;
import com.project.fitness.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;

    @PostMapping
    public ResponseEntity<ActivityResponse> trackActivity(
            Authentication authentication,
            @RequestBody ActivityRequest activityRequest) {
        String userId = (String) authentication.getPrincipal();
        return ResponseEntity.ok(activityService.trackActivity(userId, activityRequest));
    }

    @GetMapping
    public ResponseEntity<List<ActivityResponse>> getUserActivity(
            Authentication authentication,
            @RequestHeader(value = "X-User-ID", required = false) String headerUserId) {
        String userId = (String) authentication.getPrincipal();
        return ResponseEntity.ok(activityService.getUserActivities(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ActivityResponse> getActivity(
            Authentication authentication,
            @PathVariable String id) {
        String userId = (String) authentication.getPrincipal();
        return ResponseEntity.ok(activityService.getActivityById(userId, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteActivity(
            Authentication authentication,
            @PathVariable String id) {
        String userId = (String) authentication.getPrincipal();
        activityService.deleteActivity(userId, id);
        return ResponseEntity.noContent().build();
    }
}
