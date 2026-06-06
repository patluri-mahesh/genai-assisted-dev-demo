package com.genai.rag.model;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SourceChunk {
    private String text;
    private String source;
    private double score;
}