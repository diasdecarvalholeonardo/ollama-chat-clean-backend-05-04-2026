package com.leo.ai.ollamachat.rag.service;

import com.leo.ai.ollamachat.agent.AgentPlannerService;
import com.leo.ai.ollamachat.domain.document.DocumentChunk;
import com.leo.ai.ollamachat.embedding.cache.CachedResult;
import com.leo.ai.ollamachat.embedding.cache.SemanticCacheService;
import com.leo.ai.ollamachat.llm.LLMClient;
import com.leo.ai.ollamachat.rag.config.RagTuningProperties;
import com.leo.ai.ollamachat.rag.dto.*;
import com.leo.ai.ollamachat.rag.logging.RagLogger;
import com.leo.ai.ollamachat.rag.metrics.RagMetrics;
import com.leo.ai.ollamachat.rag.router.QueryRouterService;
import com.leo.ai.ollamachat.rag.router.QueryType;
import com.leo.ai.ollamachat.retrieval.service.HybridRetrievalService;
import com.leo.ai.ollamachat.retrieval.service.WebSearchService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RagService {

    private final HybridRetrievalService hybridSearchService;
    private final VectorSearchService vectorSearchService;
    private final RerankerService rerankerService;
    private final MultiQueryService multiQueryService;
    private final ContextCompressionService contextCompressionService;
    private final SelfRagService selfRagService;
    private final QueryRouterService queryRouterService;
    private final WebSearchService webSearchService;
    private final AgentPlannerService agentPlannerService;
    private final SemanticCacheService cacheService;
    private final RagLogger ragLogger;
    private final LLMClient llm;
    private final RagTuningProperties tuning;

    private static final double CACHE_STRONG_THRESHOLD = 0.92;
    private static final double CACHE_WEAK_THRESHOLD = 0.80;
    private static final int MAX_CONTEXT_CHARS = 12000;

    @Value("${rag.retrieval.top-k:5}")
    private int defaultTopK;

    public RagService(
            HybridRetrievalService hybridSearchService,
            VectorSearchService vectorSearchService,
            RerankerService rerankerService,
            MultiQueryService multiQueryService,
            ContextCompressionService contextCompressionService,
            SelfRagService selfRagService,
            QueryRouterService queryRouterService,
            WebSearchService webSearchService,
            AgentPlannerService agentPlannerService,
            SemanticCacheService cacheService,
            LLMClient llm,
            RagTuningProperties tuning,
            RagLogger ragLogger
    ) {
        this.hybridSearchService = hybridSearchService;
        this.vectorSearchService = vectorSearchService;
        this.rerankerService = rerankerService;
        this.multiQueryService = multiQueryService;
        this.contextCompressionService = contextCompressionService;
        this.selfRagService = selfRagService;
        this.queryRouterService = queryRouterService;
        this.webSearchService = webSearchService;
        this.agentPlannerService = agentPlannerService;
        this.cacheService = cacheService;
        this.llm = llm;
        this.tuning = tuning;
        this.ragLogger = ragLogger;
    }

    public RagResponse ask(String question) {
        return ask(question, null, false);
    }

    public RagResponse ask(String question, Integer topK, boolean debug) {

        long start = System.currentTimeMillis();
        RagMetrics metrics = new RagMetrics();

        // =====================================================
        // 🔥 CACHE
        // =====================================================
        Optional<CachedResult> cache = cacheService.findBestMatch(question);

        if (cache.isPresent() && cache.get().getScore() >= CACHE_STRONG_THRESHOLD) {
            return new RagResponse(
                    cache.get().getResponse(),
                    List.of(),
                    metrics
            );
        }

        // =====================================================
        // 🔥 ROUTER
        // =====================================================
        QueryType route = queryRouterService.route(question);

        if (route == QueryType.LLM) {
            String answer = llm.generate(question);
            cacheService.store(question, answer);
            return new RagResponse(answer, List.of(), metrics);
        }

        int effectiveTopK = (topK == null || topK <= 0) ? defaultTopK : topK;
        int searchK = Math.max(effectiveTopK * 4, 20);

        // =====================================================
        // 🔥 MULTI QUERY
        // =====================================================
        List<String> queries = new ArrayList<>();
        queries.add(question);

        try {
            queries.addAll(multiQueryService.generateQueries(question));
        } catch (Exception ignored) {}

        // =====================================================
        // 🔥 RETRIEVAL (AQUI ESTÁ A FUSÃO REAL)
        // =====================================================
        List<DocumentChunk> retrieved = new ArrayList<>();

        for (String q : queries) {

            // 🔥 1. Tenta híbrido primeiro
            List<DocumentChunk> results = hybridSearchService.search(q, searchK);

            // 🔥 2. FALLBACK para vetorial puro
            if (results == null || results.isEmpty()) {
                results = vectorSearchService.search(q, searchK);
            }

            retrieved.addAll(results);
        }

        // 🔥 fallback absoluto (caso extremo)
        if (retrieved.isEmpty()) {
            retrieved = vectorSearchService.search(question, searchK);
        }

        // =====================================================
        // 🔥 DEDUP
        // =====================================================
        List<DocumentChunk> unique = retrieved.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(
                                DocumentChunk::getContent,
                                c -> c,
                                (a, b) -> a
                        ),
                        m -> new ArrayList<>(m.values())
                ));

        // =====================================================
        // 🔥 RERANK
        // =====================================================
        List<DocumentChunk> reranked =
                rerankerService.rerank(question, unique, effectiveTopK);

        // =====================================================
        // 🔥 CONTEXT
        // =====================================================
        String context = buildContext(reranked);

        // =====================================================
        // 🔥 LLM (AGORA USANDO CONTEXTO REAL)
        // =====================================================
        String answer = llm.generate(question, buildPrompt(context));

        // =====================================================
        // 🔥 SELF-RAG
        // =====================================================
        boolean verified = selfRagService.verify(question, answer, context);

        if (!verified) {
            answer += "\n\n⚠️ Baixa confiança na resposta.";
        }

        cacheService.store(question, answer);

        metrics.setTotalTime(System.currentTimeMillis() - start);

        return new RagResponse(answer, List.of(), metrics);
    }

    // =====================================================
    // 🔧 AUX
    // =====================================================

    private String buildContext(List<DocumentChunk> chunks) {
        return chunks.stream()
                .limit(5)
                .map(c -> c.getContent())
                .collect(Collectors.joining("\n\n"));
    }

    private String buildPrompt(String context) {
        return """
        Use apenas o contexto abaixo para responder.

        CONTEXTO:
        """ + context;
    }
    
    public RagDebugResponse debug(String question) {

        long start = System.currentTimeMillis();
        RagMetrics metrics = new RagMetrics();

        try {
            ragLogger.logStart(question);

            int topK = defaultTopK;
            int searchK = Math.max(topK * 4, 20);

            // =====================================================
            // 🔥 MULTI QUERY
            // =====================================================
            List<String> queries = new ArrayList<>();
            queries.add(question);

            try {
                queries.addAll(multiQueryService.generateQueries(question));
            } catch (Exception ignored) {}

            metrics.setQueriesGenerated(queries.size());

            // =====================================================
            // 🔥 RETRIEVAL (COM FALLBACK REAL)
            // =====================================================
            List<DocumentChunk> retrieved = new ArrayList<>();

            for (String q : queries) {

                List<DocumentChunk> results = hybridSearchService.search(q, searchK);

                if (results == null || results.isEmpty()) {
                    results = vectorSearchService.search(q, searchK);
                }

                retrieved.addAll(results);
            }

            if (retrieved.isEmpty()) {
                retrieved = vectorSearchService.search(question, searchK);
            }

            metrics.setRetrievedChunks(retrieved.size());

            // =====================================================
            // 🔥 DEDUP
            // =====================================================
            List<DocumentChunk> unique = retrieved.stream()
                    .collect(Collectors.collectingAndThen(
                            Collectors.toMap(
                                    DocumentChunk::getContent,
                                    c -> c,
                                    (a, b) -> a
                            ),
                            m -> new ArrayList<>(m.values())
                    ));

            // =====================================================
            // 🔥 RERANK
            // =====================================================
            List<DocumentChunk> reranked =
                    rerankerService.rerank(question, unique, topK);

            metrics.setRerankedChunks(reranked.size());

            // =====================================================
            // 🔥 CONTEXTO + PROMPT
            // =====================================================
            String context = buildContext(reranked);
            String prompt = buildPrompt(context);

            // =====================================================
            // 🔥 LLM
            // =====================================================
            String answer = llm.generate(question, prompt);

            metrics.setTotalTime(System.currentTimeMillis() - start);

            // =====================================================
            // 🔥 RESPONSE
            // =====================================================
            RagDebugResponse debug = new RagDebugResponse();
            debug.setQuestion(question);
            debug.setAnswer(answer);
            debug.setContext(context);
            debug.setPrompt(prompt);
            debug.setQueries(queries);
            debug.setMetrics(metrics);

            return debug;

        } catch (Exception e) {
            ragLogger.error(e);
            throw new RuntimeException("Erro no debug RAG", e);
        }
    }
    
}