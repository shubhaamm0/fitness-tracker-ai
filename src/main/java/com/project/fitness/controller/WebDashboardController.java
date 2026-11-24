package com.project.fitness.controller;

import com.project.fitness.dto.ActivityResponse;
import com.project.fitness.dto.WorkoutPlanResponse;
import com.project.fitness.model.Activity;
import com.project.fitness.model.ActivityType;
import com.project.fitness.model.FitnessChatHistory;
import com.project.fitness.model.User;
import com.project.fitness.repository.ActivityRepository;
import com.project.fitness.repository.UserRepository;
import com.project.fitness.service.ActivityService;
import com.project.fitness.service.AiFitnessService;
import com.project.fitness.service.WorkoutService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class WebDashboardController {

    private final UserRepository userRepository;
    private final ActivityRepository activityRepository;
    private final ActivityService activityService;
    private final AiFitnessService aiFitnessService;
    private final WorkoutService workoutService;

    @GetMapping("/")
    public String root() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        String userId = (String) authentication.getPrincipal();
        User user = userRepository.findById(userId).orElseThrow();

        List<Activity> activities = activityRepository.findByUserId(userId);

        int totalActivities = activities.size();
        int totalDuration = activities.stream().mapToInt(a -> a.getDuration() != null ? a.getDuration() : 0).sum();
        int totalCalories = activities.stream().mapToInt(a -> a.getCaloriesBurned() != null ? a.getCaloriesBurned() : 0).sum();

        // Weekly summary (last 7 days activities)
        List<Activity> recentWorkouts = activities.stream()
                .sorted(Comparator.comparing(Activity::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(5)
                .collect(Collectors.toList());

        List<WorkoutPlanResponse> plans = workoutService.getUserPlans(userId);

        model.addAttribute("user", user);
        model.addAttribute("totalActivities", totalActivities);
        model.addAttribute("totalDuration", totalDuration);
        model.addAttribute("totalCalories", totalCalories);
        model.addAttribute("recentWorkouts", recentWorkouts);
        model.addAttribute("workoutPlans", plans);
        model.addAttribute("activityTypes", ActivityType.values());
        model.addAttribute("activePage", "dashboard");

        return "dashboard";
    }

    @GetMapping("/activities")
    public String activitiesPage(Authentication authentication, Model model) {
        String userId = (String) authentication.getPrincipal();
        User user = userRepository.findById(userId).orElseThrow();

        List<ActivityResponse> activities = activityService.getUserActivities(userId);

        model.addAttribute("user", user);
        model.addAttribute("activities", activities);
        model.addAttribute("activityTypes", ActivityType.values());
        model.addAttribute("activePage", "activities");

        return "activities";
    }

    @GetMapping("/ai/chat")
    public String aiChatPage(Authentication authentication, Model model) {
        String userId = (String) authentication.getPrincipal();
        User user = userRepository.findById(userId).orElseThrow();

        List<FitnessChatHistory> chatHistory = aiFitnessService.getChatHistory(userId);

        model.addAttribute("user", user);
        model.addAttribute("chatHistory", chatHistory);
        model.addAttribute("activePage", "ai-chat");

        return "ai-chat";
    }

    @GetMapping("/ai/recommendations")
    public String aiRecommendationsPage(Authentication authentication, Model model) {
        String userId = (String) authentication.getPrincipal();
        User user = userRepository.findById(userId).orElseThrow();

        model.addAttribute("user", user);
        model.addAttribute("activityTypes", ActivityType.values());
        model.addAttribute("activePage", "ai-recommendations");

        return "ai-recommendations";
    }

    @GetMapping("/ai/workout-plan")
    public String workoutPlanPage(Authentication authentication, Model model) {
        String userId = (String) authentication.getPrincipal();
        User user = userRepository.findById(userId).orElseThrow();

        List<WorkoutPlanResponse> plans = workoutService.getUserPlans(userId);

        model.addAttribute("user", user);
        model.addAttribute("plans", plans);
        model.addAttribute("activePage", "workout-plan");

        return "workout-plan";
    }

    @GetMapping("/analytics")
    public String analyticsPage(Authentication authentication, Model model) {
        String userId = (String) authentication.getPrincipal();
        User user = userRepository.findById(userId).orElseThrow();

        List<Activity> activities = activityRepository.findByUserId(userId);

        int totalActivities = activities.size();
        int totalDuration = activities.stream().mapToInt(a -> a.getDuration() != null ? a.getDuration() : 0).sum();
        int totalCalories = activities.stream().mapToInt(a -> a.getCaloriesBurned() != null ? a.getCaloriesBurned() : 0).sum();
        double avgDuration = totalActivities > 0 ? (double) totalDuration / totalActivities : 0;

        Map<String, Integer> countsByType = new HashMap<>();
        for (Activity a : activities) {
            String type = a.getType() != null ? a.getType().name() : "OTHER";
            countsByType.put(type, countsByType.getOrDefault(type, 0) + 1);
        }

        model.addAttribute("user", user);
        model.addAttribute("totalActivities", totalActivities);
        model.addAttribute("totalDuration", totalDuration);
        model.addAttribute("totalCalories", totalCalories);
        model.addAttribute("avgDuration", String.format("%.1f", avgDuration));
        model.addAttribute("countsByType", countsByType);
        model.addAttribute("activePage", "analytics");

        return "analytics";
    }
}
