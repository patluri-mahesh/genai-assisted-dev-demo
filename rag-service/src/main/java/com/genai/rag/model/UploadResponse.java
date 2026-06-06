package com.genai.rag.model;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UploadResponse {
    private Long documentId;
    private String fileName;
    private int chunksCreated;
    private String status;
    private String message;
}