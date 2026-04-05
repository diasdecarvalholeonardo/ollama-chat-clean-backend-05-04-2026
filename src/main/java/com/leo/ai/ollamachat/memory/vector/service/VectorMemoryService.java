package com.leo.ai.ollamachat.memory.vector.service;

import com.leo.ai.ollamachat.memory.vector.model.VectorMemory;
import com.leo.ai.ollamachat.memory.vector.repository.VectorMemoryRepository;
import com.leo.ai.ollamachat.embedding.service.EmbeddingServiceInterface;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço de Memória Vetorial unificado:
 * - Permite salvar memórias com sessionId
 * - Busca memórias semanticamente similares
 * - Compatível com persistência de embeddings como JSON (pgvector workaround)
 */
@Service
public class VectorMemoryService {

    private final VectorMemoryRepository repository;
    private final EmbeddingServiceInterface embeddingService;

    public VectorMemoryService(
            VectorMemoryRepository repository,
            EmbeddingServiceInterface embeddingService) {
        this.repository = repository;
        this.embeddingService = embeddingService;
    }

    // =========================
    // SALVA MEMÓRIA
    // =========================

    /**
     * Salva memória genérica (ex: "Q&A")
     */
    public void storeMemory(String sessionId, String content) {
        float[] embedding = embeddingService.embed(content);

        VectorMemory memory = new VectorMemory();
        memory.setSessionId(sessionId);
        memory.setContent(content);
        memory.setEmbedding(embedding); // converte para JSON automaticamente

        repository.save(memory);
    }

    /**
     * Salva memória baseada em pergunta e resposta
     */
    public void storeMemory(String question, String answer, boolean isQAMode) {
        String content = isQAMode ? "Q: " + question + "\nA: " + answer : answer;
        storeMemory(question, content);
    }

    // =========================
    // BUSCA MEMÓRIAS SEMANTICAMENTE SIMILARES
    // =========================

    public String retrieveRelevantMemory(String query) {
        float[] embedding = embeddingService.embed(query);
        String vectorString = convertToVectorString(embedding);

        List<VectorMemory> memories = repository.searchSimilar(vectorString, 3);

        return memories.stream()
                .map(VectorMemory::getContent)
                .collect(Collectors.joining("\n"));
    }

    // =========================
    // CONVERSÃO EMBEDDING → STRING (para pgvector)
    // =========================

    private String convertToVectorString(float[] vector) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < vector.length; i++) {
            sb.append(vector[i]);
            if (i < vector.length - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    // =========================
    // MÉTODO AUXILIAR: REPOSITORY SEARCH
    // =========================

    public List<VectorMemory> searchSimilar(String embedding, int limit) {
        return repository.searchSimilar(embedding, limit);
    }
}