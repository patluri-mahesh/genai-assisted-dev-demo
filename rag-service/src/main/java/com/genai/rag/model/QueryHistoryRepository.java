package com.genai.rag.model;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QueryHistoryRepository extends JpaRepository<QueryHistory, Long> {
    List<QueryHistory> findTop20ByOrderByAskedAtDesc();
}