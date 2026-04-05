package com.leo.ai.ollamachat.ingestion.service;

import com.leo.ai.ollamachat.domain.document.DocumentChunk;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IngestionAsyncService {

    private final ChunkWriterService writerService;

    public IngestionAsyncService(ChunkWriterService writerService) {
        this.writerService = writerService;
    }

    @Async("ingestionExecutor")
    public void processAsync(String filePath) {

        System.out.println("🚀 Iniciando ingestão async: " + filePath);

        List<DocumentChunk> chunks = generateChunks(filePath);

        int index = 0;

        for (DocumentChunk chunk : chunks) {
            try {
                System.out.println("🧩 CHUNK " + index++);
                writerService.saveChunk(chunk);
            } catch (Exception e) {
                System.err.println("❌ Erro no chunk " + index);
                e.printStackTrace();
            }
        }
    }

    private List<DocumentChunk> generateChunks(String filePath) {
        // 👉 Aqui você conecta com seu pipeline real
        return List.of();
    }
}
