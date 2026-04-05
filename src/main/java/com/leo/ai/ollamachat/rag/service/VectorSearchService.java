package com.leo.ai.ollamachat.rag.service;

import com.leo.ai.ollamachat.chat.dto.ChatRequest;
import com.leo.ai.ollamachat.domain.cache.SemanticCacheEntry;
import com.leo.ai.ollamachat.domain.document.DocumentChunk;
import com.leo.ai.ollamachat.domain.rag.RagDocument;
import com.leo.ai.ollamachat.embedding.service.EmbeddingService;
import com.leo.ai.ollamachat.repository.jpa.cache.SemanticCacheRepository;
import com.leo.ai.ollamachat.repository.jpa.rag.RagRepository;
import com.leo.ai.ollamachat.repository.DocumentChunkRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VectorSearchService {

    private static final Logger log = LoggerFactory.getLogger(VectorSearchService.class);

    private final VectorStore vectorStore;
    private final DocumentChunkRepository repository;
    private final SemanticCacheRepository cacheRepository;

    // 🔥 NOVO RAG REAL
    private final RagRepository ragRepository;
    private final EmbeddingService embeddingService;

    public VectorSearchService(
            VectorStore vectorStore,
            DocumentChunkRepository repository,
            SemanticCacheRepository cacheRepository,
            RagRepository ragRepository,
            EmbeddingService embeddingService
    ) {
        this.vectorStore = vectorStore;
        this.repository = repository;
        this.cacheRepository = cacheRepository;
        this.ragRepository = ragRepository;
        this.embeddingService = embeddingService;
    }

    // =========================================================
    // 🔥 PIPELINE PRINCIPAL (VERSÃO HÍBRIDA COMPLETA)
    // =========================================================
    public List<DocumentChunk> search(String query, int topK) {

        if (query == null || query.isBlank()) {
            return List.of();
        }

        try {
            log.info("🔍 Busca iniciada: {}", query);

            // =====================================================
            // 1️⃣ EMBEDDING (NOVO PADRÃO)
            // =====================================================
            float[] embeddingArray = embeddingService.generateEmbedding(query);

            if (embeddingArray == null || embeddingArray.length == 0) {
                return List.of();
            }

            String embedding = DocumentChunk.toPgVector(embeddingArray);

            // =====================================================
            // 2️⃣ CACHE SEMÂNTICO
            // =====================================================
            List<SemanticCacheEntry> cacheResults =
                    cacheRepository.findTop1Similar(embedding);

            if (cacheResults != null && !cacheResults.isEmpty()) {

                log.info("⚡ CACHE HIT");

                SemanticCacheEntry cache = cacheResults.get(0);

                DocumentChunk chunk = new DocumentChunk();
                chunk.setId(cache.getId());
                chunk.setContent(cache.getResponse());
                chunk.setScore(1.0);

                return List.of(chunk);
            }

            // =====================================================
            // 3️⃣ 🔥 RAG NOVO (RagDocument + pgvector)
            // =====================================================
            List<RagDocument> ragDocs =
                    ragRepository.findTopKSimilar(embedding, topK);

            if (ragDocs != null && !ragDocs.isEmpty()) {

                log.info("🧠 RAG (novo) retornou {} chunks", ragDocs.size());

                return ragDocs.stream()
                        .map(this::convertRagToChunk)
                        .collect(Collectors.toList());
            }

            // =====================================================
            // 4️⃣ 🔥 BUSCA MODERNA (DocumentChunk com score)
            // =====================================================
            List<Object[]> results =
                    repository.searchSimilarWithScore(embedding, topK);

            if (results != null && !results.isEmpty()) {

                List<DocumentChunk> chunks = mapWithScore(results);

                chunks.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));

                return chunks;
            }

            // =====================================================
            // 6️⃣ 🔁 FALLBACK FINAL (Spring AI)
            // =====================================================
            return fallbackSearch(query, topK);

        } catch (Exception e) {
            log.error("❌ Erro na busca híbrida", e);
            return List.of();
        }
    }

    // =========================================================
    // 🔹 OVERLOAD
    // =========================================================
    public List<DocumentChunk> search(ChatRequest request, int topK) {

        if (request == null || request.getMessage() == null) {
            return List.of();
        }

        return search(request.getMessage(), topK);
    }

    // =========================================================
    // 🔥 CONVERSÃO RAG → CHUNK
    // =========================================================
    private DocumentChunk convertRagToChunk(RagDocument doc) {

        DocumentChunk chunk = new DocumentChunk();

        chunk.setId(doc.getId());
        chunk.setContent(doc.getContent());
        chunk.setSource(doc.getSource());
        chunk.setChunkIndex(doc.getChunkIndex());
        chunk.setScore(0.9); // 🔥 score padrão (ajustável)

        return chunk;
    }

    // =========================================================
    // 🔥 MAPPER COM SCORE
    // =========================================================
    private List<DocumentChunk> mapWithScore(List<Object[]> results) {

        List<DocumentChunk> chunks = new ArrayList<>();

        for (Object[] row : results) {

            DocumentChunk chunk = new DocumentChunk();

            chunk.setId(((Number) row[0]).longValue());
            chunk.setContent((String) row[1]);
            chunk.setEmbedding((String) row[2]);
            chunk.setChunkIndex((Integer) row[3]);
            chunk.setDocumentId((String) row[4]);
            chunk.setSource((String) row[5]);
            chunk.setMetadata((String) row[6]);

            Double score = (Double) row[row.length - 1];
            chunk.setScore(score);

            chunks.add(chunk);
        }

        return chunks;
    }

    // =========================================================
    // 🔁 FALLBACK SPRING AI
    // =========================================================
    private List<DocumentChunk> fallbackSearch(String query, int topK) {

        try {
            SearchRequest request = SearchRequest.builder()
                    .query(query)
                    .topK(topK)
                    .build();

            List<Document> documents =
                    vectorStore.similaritySearch(request);

            return documents.stream()
                    .map(this::convertToChunk)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("❌ Erro no fallback", e);
            return List.of();
        }
    }

    // =========================================================
    // 🔹 CONVERSÃO Document → DocumentChunk
    // =========================================================
    private DocumentChunk convertToChunk(Document doc) {

        DocumentChunk chunk = new DocumentChunk();

        if (doc == null) {
            return chunk;
        }

        chunk.setContent(doc.getText());

        if (doc.getMetadata() != null) {

            Object id = doc.getMetadata().get("chunk_id");

            if (id instanceof Number) {
                chunk.setId(((Number) id).longValue());
            }
        }

        return chunk;
    }
}