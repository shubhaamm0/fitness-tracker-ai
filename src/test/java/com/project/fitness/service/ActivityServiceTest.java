package com.project.fitness.service;

import com.project.fitness.dto.ActivityRequest;
import com.project.fitness.dto.ActivityResponse;
import com.project.fitness.model.Activity;
import com.project.fitness.model.ActivityType;
import com.project.fitness.model.User;
import com.project.fitness.repository.ActivityRepository;
import com.project.fitness.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActivityServiceTest {

    @Mock
    private ActivityRepository activityRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ActivityService activityService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id("user-1")
                .email("user@test.com")
                .firstName("John")
                .lastName("Doe")
                .build();
    }

    @Test
    void testTrackActivity_Success() {
        when(userRepository.findById("user-1")).thenReturn(Optional.of(testUser));

        Activity saved = Activity.builder()
                .id("act-999")
                .user(testUser)
                .type(ActivityType.CYCLING)
                .duration(45)
                .caloriesBurned(400)
                .startTime(LocalDateTime.now())
                .build();

        when(activityRepository.save(any(Activity.class))).thenReturn(saved);

        ActivityRequest request = new ActivityRequest();
        request.setType(ActivityType.CYCLING);
        request.setDuration(45);
        request.setCaloriesBurned(400);

        ActivityResponse response = activityService.trackActivity("user-1", request);

        assertNotNull(response);
        assertEquals("act-999", response.getId(), "Activity ID must match saved activity, not user ID");
        assertEquals("user-1", response.getUserId());
        assertEquals(ActivityType.CYCLING, response.getType());
        assertEquals(45, response.getDuration());
    }

    @Test
    void testGetUserActivities_Success() {
        Activity act = Activity.builder()
                .id("act-1")
                .user(testUser)
                .type(ActivityType.RUNNING)
                .duration(30)
                .caloriesBurned(300)
                .build();

        when(activityRepository.findByUserId("user-1")).thenReturn(List.of(act));

        List<ActivityResponse> responses = activityService.getUserActivities("user-1");

        assertEquals(1, responses.size());
        assertEquals("act-1", responses.get(0).getId());
    }

    @Test
    void testDeleteActivity_Unauthorized() {
        User otherUser = User.builder().id("other-user").build();
        Activity act = Activity.builder()
                .id("act-1")
                .user(otherUser)
                .build();

        when(activityRepository.findById("act-1")).thenReturn(Optional.of(act));

        assertThrows(RuntimeException.class, () -> activityService.deleteActivity("user-1", "act-1"));
        verify(activityRepository, never()).delete(any());
    }
}
