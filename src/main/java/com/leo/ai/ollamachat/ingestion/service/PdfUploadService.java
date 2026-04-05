package com.leo.ai.ollamachat.ingestion.service;

import com.leo.ai.ollamachat.embedding.service.EmbeddingServiceInterface;
import com.leo.ai.ollamachat.memory.vector.model.VectorMemory;
import com.leo.ai.ollamachat.memory.vector.repository.VectorMemoryRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

@Service
public class PdfUploadService {

    private final EmbeddingServiceInterface embeddingService;
    private final VectorMemoryRepository repository;

    public PdfUploadService(EmbeddingServiceInterface embeddingService,
                            VectorMemoryRepository repository) {
        this.embeddingService = embeddingService;
        this.repository = repository;
    }

    /**
     * Recebe o PDF, extrai texto, gera embedding e salva no banco
     */
    public void uploadPdf(String sessionId, MultipartFile file) throws IOException {

        // 1️⃣ Extrai texto do PDF
        String text = extractTextFromPdf(file);

        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("PDF não contém texto válido");
        }

        // 2️⃣ Gera embedding
        float[] embedding = embeddingService.embed(text);

        // 3️⃣ Cria objeto VectorMemory
        VectorMemory memory = new VectorMemory();
        memory.setSessionId(sessionId);
        memory.setContent(text);
        memory.setEmbedding(embedding); // ⚡ float[] direto para pgvector

        // 4️⃣ Salva no banco
        repository.save(memory);
    }

    /**
     * Extrai texto do PDF usando Apache PDFBox
     */
    private String extractTextFromPdf(MultipartFile file) throws IOException {
        try (PDDocument document = Loader.loadPDF(file.getInputStream().readAllBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document).trim();
        }
    }
}
