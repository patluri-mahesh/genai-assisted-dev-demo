package com.genai.rag.model;
import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class QueryResponse {
    private String question;
    private String answer;
    private List<SourceChunk> sources;
    private int chunksRetrieved;
    private long processingTimeMs;
}