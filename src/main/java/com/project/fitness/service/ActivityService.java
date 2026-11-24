package com.project.fitness.service;

import com.project.fitness.dto.ActivityRequest;
import com.project.fitness.dto.ActivityResponse;
import com.project.fitness.model.Activity;
import com.project.fitness.model.User;
import com.project.fitness.repository.ActivityRepository;
import com.project.fitness.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final UserRepository userRepository;

    public ActivityResponse trackActivity(String authenticatedUserId, ActivityRequest activityRequest) {
        User user = userRepository.findById(authenticatedUserId)
                .orElseThrow(() -> new RuntimeException("Invalid user: " + authenticatedUserId));

        Activity activity = Activity.builder()
                .user(user)
                .type(activityRequest.getType())
                .duration(activityRequest.getDuration())
                .caloriesBurned(activityRequest.getCaloriesBurned())
                .startTime(activityRequest.getStartTime() != null ? activityRequest.getStartTime() : LocalDateTime.now())
                .additionalMetics(activityRequest.getAdditionalMetics())
                .build();

        Activity savedActivity = activityRepository.save(activity);
        return mapToResponse(savedActivity);
    }

    // Overload for backward compatibility with existing services
    public ActivityResponse trackActivity(ActivityRequest activityRequest) {
        return trackActivity(activityRequest.getUserId(), activityRequest);
    }

    public ActivityResponse mapToResponse(Activity activity) {
        ActivityResponse response = new ActivityResponse();
        response.setId(activity.getId()); // FIXED: correctly sets activity ID instead of user ID
        response.setUserId(activity.getUser().getId());
        response.setType(activity.getType());
        response.setDuration(activity.getDuration());
        response.setCaloriesBurned(activity.getCaloriesBurned());
        response.setStartTime(activity.getStartTime());
        response.setAdditionalMetics(activity.getAdditionalMetics());
        response.setCreatedAt(activity.getCreatedAt());
        response.setUpdateAt(activity.getUpdatedAt());
        return response;
    }

    public List<ActivityResponse> getUserActivities(String userId) {
        List<Activity> activityList = activityRepository.findByUserId(userId);
        return activityList.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ActivityResponse getActivityById(String authenticatedUserId, String activityId) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("Activity not found with id: " + activityId));

        if (!activity.getUser().getId().equals(authenticatedUserId)) {
            throw new RuntimeException("Unauthorized: You do not own this activity");
        }

        return mapToResponse(activity);
    }

    public void deleteActivity(String authenticatedUserId, String activityId) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("Activity not found with id: " + activityId));

        if (!activity.getUser().getId().equals(authenticatedUserId)) {
            throw new RuntimeException("Unauthorized: You do not own this activity");
        }

        activityRepository.delete(activity);
    }
}
