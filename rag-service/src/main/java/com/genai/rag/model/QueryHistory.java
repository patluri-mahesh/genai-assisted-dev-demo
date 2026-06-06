package com.genai.rag.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "query_history")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class QueryHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, columnDefinition = "TEXT") private String question;
    @Column(nullable = false, columnDefinition = "TEXT") private String answer;
    @Column(columnDefinition = "TEXT") private String sourcesUsed;
    private int relevantChunksFound;
    private long processingTimeMs;
    @Column(updatable = false) private LocalDateTime askedAt;

    @PrePersist
    protected void onCreate() { askedAt = LocalDateTime.now(); }
}