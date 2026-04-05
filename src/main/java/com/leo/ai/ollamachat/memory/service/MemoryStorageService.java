package com.leo.ai.ollamachat.memory.service;

import com.leo.ai.ollamachat.embedding.service.EmbeddingServiceInterface;
import com.leo.ai.ollamachat.memory.vector.model.VectorMemory;
import com.leo.ai.ollamachat.memory.vector.repository.VectorMemoryRepository;
import org.springframework.stereotype.Service;

/**
 * MemoryStorageService atualizado:
 * - Usa EmbeddingServiceInterface para gerar embeddings
 * - Persistência de memória vetorial no VectorMemoryRepository
 * - Compatível com pgvector
 */
@Service
public class MemoryStorageService {

    private final EmbeddingServiceInterface embeddingService;
    private final VectorMemoryRepository repository;

    public MemoryStorageService(
            EmbeddingServiceInterface embeddingService,
            VectorMemoryRepository repository) {
        this.embeddingService = embeddingService;
        this.repository = repository;
    }

    /**
     * Armazena um memory embedding associado a uma sessão
     */
    public void storeMemory(String sessionId, String memory) {

        // 🔥 Gera embedding usando o serviço consolidado
        float[] embedding = embeddingService.embed(memory);

        VectorMemory vectorMemory = new VectorMemory();
        vectorMemory.setSessionId(sessionId);
        vectorMemory.setContent(memory);
        vectorMemory.setEmbedding(embedding);

        repository.save(vectorMemory);
    }
}