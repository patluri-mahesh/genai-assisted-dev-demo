package com.genai.rag.service;

import com.genai.rag.embedding.EmbeddingService;
import com.genai.rag.model.*;
import com.genai.rag.vectorstore.InMemoryVectorStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentProcessor {

    private final InMemoryVectorStore vectorStore;
    private final EmbeddingService embeddingService;
    private final DocumentMetadataRepository metadataRepository;

    private static final int CHUNK_SIZE = 1500;
    private static final int CHUNK_OVERLAP = 200;

    public UploadResponse processDocument(MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        String contentType = file.getContentType();

        DocumentMetadata metadata = DocumentMetadata.builder()
            .fileName(fileName).fileType(contentType != null ? contentType : "unknown")
            .fileSizeBytes(file.getSize()).status(DocumentStatus.PROCESSING).build();
        metadata = metadataRepository.save(metadata);

        try {
            String text = extractText(file, contentType);
            List<String> chunks = splitIntoChunks(text, CHUNK_SIZE, CHUNK_OVERLAP);
            List<float[]> embeddings = embeddingService.embedBatch(chunks);

            for (int i = 0; i < chunks.size(); i++) {
                vectorStore.addEmbedding(UUID.randomUUID().toString(), chunks.get(i), embeddings.get(i), fileName);
            }

            metadata.setChunkCount(chunks.size());
            metadata.setStatus(DocumentStatus.INDEXED);
            metadata.setProcessedAt(LocalDateTime.now());
            metadataRepository.save(metadata);

            return UploadResponse.builder()
                .documentId(metadata.getId()).fileName(fileName)
                .chunksCreated(chunks.size()).status("INDEXED")
                .message("Document successfully indexed. Ready for querying.").build();

        } catch (Exception e) {
            metadata.setStatus(DocumentStatus.FAILED);
            metadata.setErrorMessage(e.getMessage());
            metadataRepository.save(metadata);
            throw e;
        }
    }

    private String extractText(MultipartFile file, String contentType) throws IOException {
        if (contentType != null && contentType.equals("application/pdf")) {
            try (PDDocument document = PDDocument.load(file.getInputStream())) {
                return new PDFTextStripper().getText(document);
            }
        }
        return new String(file.getBytes());
    }

    private List<String> splitIntoChunks(String text, int chunkSize, int overlap) {
        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + chunkSize, text.length());
            if (end < text.length()) {
                int lastPeriod = text.lastIndexOf('.', end);
                int lastNewline = text.lastIndexOf('\n', end);
                int boundary = Math.max(lastPeriod, lastNewline);
                if (boundary > start + (chunkSize / 2)) end = boundary + 1;
            }
            String chunk = text.substring(start, end).trim();
            if (!chunk.isEmpty()) chunks.add(chunk);
            start = end - overlap;
            if (start >= text.length()) break;
        }
        return chunks;
    }
}