package com.genai.rag.controller;

import com.genai.rag.model.*;
import com.genai.rag.service.DocumentProcessor;
import com.genai.rag.service.RagQueryService;
import com.genai.rag.vectorstore.InMemoryVectorStore;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/rag")
@RequiredArgsConstructor
public class RagController {

    private final DocumentProcessor documentProcessor;
    private final RagQueryService ragQueryService;
    private final DocumentMetadataRepository metadataRepository;
    private final QueryHistoryRepository queryHistoryRepository;
    private final InMemoryVectorStore vectorStore;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<UploadResponse>> uploadDocument(
            @RequestParam("file") MultipartFile file) {
        try {
            UploadResponse response = documentProcessor.processDocument(file);
            return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to process document: " + e.getMessage()));
        }
    }

    @PostMapping("/query")
    public ResponseEntity<ApiResponse<QueryResponse>> query(@Valid @RequestBody QueryRequest request) {
        return ResponseEntity.ok(ApiResponse.success(ragQueryService.query(request)));
    }

    @GetMapping("/documents")
    public ResponseEntity<ApiResponse<List<DocumentMetadata>>> listDocuments() {
        return ResponseEntity.ok(ApiResponse.success(metadataRepository.findAll()));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<QueryHistory>>> getHistory() {
        return ResponseEntity.ok(ApiResponse.success(queryHistoryRepository.findTop20ByOrderByAskedAtDesc()));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats() {
        return ResponseEntity.ok(ApiResponse.success(Map.of(
            "totalDocuments", metadataRepository.count(),
            "indexedDocuments", metadataRepository.findByStatus(DocumentStatus.INDEXED).size(),
            "totalVectorChunks", vectorStore.size(),
            "queryHistoryCount", queryHistoryRepository.count()
        )));
    }

    @DeleteMapping("/clear")
    public ResponseEntity<ApiResponse<String>> clearVectorStore() {
        vectorStore.clear();
        return ResponseEntity.ok(ApiResponse.success("Vector store cleared."));
    }
}