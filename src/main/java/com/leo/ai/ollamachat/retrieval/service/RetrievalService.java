package com.leo.ai.ollamachat.retrieval.service;

import org.springframework.stereotype.Service;
import java.util.List;

import com.leo.ai.ollamachat.domain.document.DocumentChunk;
import com.leo.ai.ollamachat.repository.DocumentChunkRepository;
import com.leo.ai.ollamachat.embedding.service.EmbeddingService;

@Service
public class RetrievalService {

    private final EmbeddingService embeddingService;
    private final DocumentChunkRepository repository;

    public RetrievalService(EmbeddingService embeddingService,
                            DocumentChunkRepository repository) {
        this.embeddingService = embeddingService;
        this.repository = repository;
    }

    public List<DocumentChunk> searchSimilar(String query, int limit) {

        // 1️⃣ Gera embedding normalmente
        float[] queryEmbedding = embeddingService.generateEmbedding(query);

        // 2️⃣ 🔥 CONVERTE PARA PGVECTOR STRING
        String vector = toPgVector(queryEmbedding);

        // 3️⃣ Agora chama corretamente o repository
        return repository.findTopSimilar(vector, limit);
    }

    /**
     * Converte float[] para formato pgvector
     * Exemplo: [0.12,0.33,0.91]
     */
    private String toPgVector(float[] vector) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < vector.length; i++) {
            sb.append(vector[i]);
            if (i < vector.length - 1) {
                sb.append(",");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}