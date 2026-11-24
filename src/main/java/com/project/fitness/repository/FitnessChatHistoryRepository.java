package com.project.fitness.repository;

import com.project.fitness.model.FitnessChatHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FitnessChatHistoryRepository extends JpaRepository<FitnessChatHistory, String> {

    List<FitnessChatHistory> findByUserIdOrderByCreatedAtAsc(String userId);

    List<FitnessChatHistory> findTop20ByUserIdOrderByCreatedAtDesc(String userId);

    void deleteByUserId(String userId);
}
