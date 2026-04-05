package com.leo.ai.ollamachat.chat.service;

import com.leo.ai.ollamachat.chat.dto.ChatRequest;
import com.leo.ai.ollamachat.domain.document.DocumentChunk;
import com.leo.ai.ollamachat.memory.vector.service.VectorMemoryService;
import com.leo.ai.ollamachat.cache.response.ResponseCacheService;
import com.leo.ai.ollamachat.cache.response.ContextFusionService;
import com.leo.ai.ollamachat.embedding.service.EmbeddingServiceInterface;
import com.leo.ai.ollamachat.retrieval.service.HybridRetrievalService;
import com.leo.ai.ollamachat.rag.service.*;
import com.leo.ai.ollamachat.service.chat.ChatHistoryService.ChatHistoryService;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private final QueryRewriteService rewriteService;
    private final HybridRetrievalService hybridSearchService;
    private final RerankService rerankService;
    private final ScoreFusionService scoreFusionService;
    private final ContextCompressionService compressionService;
    private final ChatHistoryService historyService;
    private final ChatModel chatModel;
    private final QueryExpansionService queryExpansionService;

    private final VectorSearchService vectorSearchService;

    private final ResponseCacheService responseCacheService;
    private final EmbeddingServiceInterface embeddingService;
    private final VectorMemoryService vectorMemoryService;
    private final ContextFusionService contextFusionService;

    public ChatService(
            QueryRewriteService rewriteService,
            HybridRetrievalService hybridSearchService,
            RerankService rerankService,
            ScoreFusionService scoreFusionService,
            ContextCompressionService compressionService,
            ChatHistoryService historyService,
            ChatModel chatModel,
            QueryExpansionService queryExpansionService,
            ResponseCacheService responseCacheService,
            EmbeddingServiceInterface embeddingService,
            VectorMemoryService vectorMemoryService,
            ContextFusionService contextFusionService,
            VectorSearchService vectorSearchService
    ) {
        this.rewriteService = rewriteService;
        this.hybridSearchService = hybridSearchService;
        this.rerankService = rerankService;
        this.scoreFusionService = scoreFusionService;
        this.compressionService = compressionService;
        this.historyService = historyService;
        this.chatModel = chatModel;
        this.queryExpansionService = queryExpansionService;
        this.responseCacheService = responseCacheService;
        this.embeddingService = embeddingService;
        this.vectorMemoryService = vectorMemoryService;
        this.contextFusionService = contextFusionService;
        this.vectorSearchService = vectorSearchService;
    }

    public String chat(ChatRequest request) {

        String userQuery = request.getMessage();

        // =====================================================
        // 🔹 CONTEXTO DE MEMÓRIA
        // =====================================================
        String memoryContext = historyService.buildContext(
                request.getSessionId(), 10
        );

        String fusedInput = contextFusionService.fuse(userQuery, memoryContext);

        // =====================================================
        // 🔹 EMBEDDING
        // =====================================================
        float[] embedding = embeddingService.embed(fusedInput);

        // =====================================================
        // 🔹 RESPONSE CACHE
        // =====================================================
        Optional<String> responseHit = responseCacheService.findSimilar(embedding);
        if (responseHit.isPresent()) {
            return saveResponse(request, responseHit.get());
        }

        // =====================================================
        // 🔹 VECTOR MEMORY
        // =====================================================
        String relevantMemory = vectorMemoryService.retrieveRelevantMemory(userQuery);
        if (!relevantMemory.isBlank()) {
            fusedInput += "\n" + relevantMemory;
        }

        // =====================================================
        // 🔥 RAG PIPELINE
        // =====================================================
        String rewrittenQuery = rewriteService.rewrite(userQuery);
        String expandedQuery = queryExpansionService.expand(rewrittenQuery, memoryContext);

        List<DocumentChunk> hybridDocs =
                hybridSearchService.search(expandedQuery, 10);

        // =====================================================
        // 🔥 VECTOR SEARCH (pgvector)
        // =====================================================
        List<DocumentChunk> vectorDocs =
                vectorSearchService.search(expandedQuery, 5)
                        .stream()
                        .filter(c -> c.getScore() >= 0.5)
                        .toList();

        // =====================================================
        // 🔥 FUSÃO HÍBRIDA
        // =====================================================
        List<DocumentChunk> mergedDocs = new ArrayList<>();
        mergedDocs.addAll(hybridDocs);
        mergedDocs.addAll(vectorDocs);

        mergedDocs = mergedDocs.stream()
                .collect(Collectors.toMap(
                        DocumentChunk::getContent,
                        c -> c,
                        (a, b) -> a
                ))
                .values()
                .stream()
                .toList();

        if (mergedDocs.isEmpty()) {
            mergedDocs = hybridDocs;
        }

        // =====================================================
        // 🔥 RERANK + FUSION
        // =====================================================
        List<DocumentChunk> rerankedDocs =
                rerankService.rerank(rewrittenQuery, mergedDocs);

        List<DocumentChunk> fusedDocs =
                scoreFusionService.fuse(rerankedDocs, rewrittenQuery);

        // =====================================================
        // 🔥 COMPRESSÃO DE CONTEXTO
        // =====================================================
        String ragContext = compressionService.compressDocuments(
                rewrittenQuery,
                fusedDocs.stream()
                        .map(c -> new org.springframework.ai.document.Document(c.getContent()))
                        .collect(Collectors.toList())
        );

        if (ragContext == null || ragContext.isBlank()) {

            ragContext = fusedDocs.stream()
                    .limit(3)
                    .map(DocumentChunk::getContent)
                    .collect(Collectors.joining("\n---\n"));

            if (ragContext.isBlank()) {
                ragContext = "NO_RELEVANT_CONTEXT";
            }
        }

        // =====================================================
        // 🔥 PROMPT FINAL
        // =====================================================
        String promptText;

        if ("NO_RELEVANT_CONTEXT".equals(ragContext)) {

            promptText = """
            Responda da melhor forma possível com base no seu conhecimento.

            PERGUNTA:
            %s
            """.formatted(fusedInput);

        } else {

            promptText = """
            Você é um assistente inteligente.

            Use o contexto abaixo para responder com precisão.
            Se não houver informação suficiente, diga que não sabe.

            CONTEXTO:
            %s

            PERGUNTA:
            %s
            """.formatted(ragContext, fusedInput);
        }

        // =====================================================
        // 🔥 CHAMADA DO MODELO
        // =====================================================
        String answer = chatModel.call(new Prompt(promptText))
                .getResult()
                .getOutput()
                .getContent();

        // =====================================================
        // 🔹 CACHE + MEMORY
        // =====================================================
        responseCacheService.save(userQuery, fusedInput, answer, embedding);
        vectorMemoryService.storeMemory(userQuery, answer);

        // =====================================================
        // 🔥 SINALIZAÇÃO DE RESPOSTA (NOVO)
        // =====================================================
        boolean usedRag = !"NO_RELEVANT_CONTEXT".equals(ragContext);

        String finalAnswer;

        if (usedRag) {
            finalAnswer = "📄 Resposta baseada em documentos:\n\n" + answer;
        } else {
            finalAnswer = "🧠 Resposta geral (sem contexto específico):\n\n" + answer;
        }

        return saveResponse(request, finalAnswer);
    }

    private String saveResponse(ChatRequest request, String answer) {

        var doc = new com.leo.ai.ollamachat.persistence.mongo.chat.ChatMessageDocument();
        doc.setSessionId(request.getSessionId());
        doc.setPrompt(request.getMessage());
        doc.setResponse(answer);
        doc.setCreatedAt(java.time.Instant.now());

        historyService.save(doc);

        return answer;
    }
}