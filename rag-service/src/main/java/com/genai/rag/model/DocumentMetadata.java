package com.genai.rag.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "document_metadata")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class DocumentMetadata {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String fileName;
    @Column(nullable = false) private String fileType;
    @Column(nullable = false) private Long fileSizeBytes;
    private int chunkCount;
    @Enumerated(EnumType.STRING) private DocumentStatus status;
    private String errorMessage;
    @Column(updatable = false) private LocalDateTime uploadedAt;
    private LocalDateTime processedAt;

    @PrePersist
    protected void onCreate() {
        uploadedAt = LocalDateTime.now();
        if (status == null) status = DocumentStatus.PENDING;
    }
}