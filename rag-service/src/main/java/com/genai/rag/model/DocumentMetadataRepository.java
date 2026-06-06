package com.genai.rag.model;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentMetadataRepository extends JpaRepository<DocumentMetadata, Long> {
    List<DocumentMetadata> findByStatus(DocumentStatus status);
    boolean existsByFileName(String fileName);
}