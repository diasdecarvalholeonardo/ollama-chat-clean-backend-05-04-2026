package com.leo.ai.ollamachat.cache.response;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

@Service
public class ResponseCacheService {

    private static final int TOP_K = 5;
    private static final double THRESHOLD = 0.92;
    private static final int TTL_HOURS = 6;

    private final ResponseCacheRepository repository;
    private final JdbcTemplate jdbcTemplate;

    public ResponseCacheService(
            ResponseCacheRepository repository,
            JdbcTemplate jdbcTemplate
    ) {
        this.repository = repository;
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 🔎 Busca semântica no cache
     */
    public Optional<String> findSimilar(float[] queryEmbedding) {

        if (queryEmbedding == null || queryEmbedding.length == 0) {
            return Optional.empty();
        }

        // 🔥 Converte para pgvector
        String vector = toPgVector(queryEmbedding);

        // 🔥 Busca no banco
        List<ResponseCacheEntry> candidates =
                repository.findTopK(vector, TOP_K);

        // 🔥 Re-ranking com cosine
        return candidates.stream()
                .map(e -> new Scored(e, cosine(queryEmbedding, e.getEmbedding())))
                .filter(s -> s.score >= THRESHOLD)
                .max(Comparator.comparingDouble(s -> s.score))
                .map(s -> s.entry.getResponse());
    }

    /**
     * 💾 SAVE DEFINITIVO (SEM HIBERNATE)
     */
    public void save(
            String query,
            String context,
            String response,
            float[] embedding
    ) {

        if (embedding == null || embedding.length == 0) {
            throw new IllegalArgumentException("Embedding inválido");
        }

        try {
            String vector = toPgVector(embedding);

            String sql = """
                INSERT INTO response_cache
                (query, context, response, embedding, expires_at)
                VALUES (?, ?, ?, ?::vector, ?)
            """;

            jdbcTemplate.update(
                    sql,
                    query,
                    context,
                    response,
                    vector,
                    LocalDateTime.now().plusHours(TTL_HOURS)
            );

        } catch (Exception e) {
            throw new RuntimeException("Erro ao salvar cache semântico", e);
        }
        System.out.println("EMBEDDING SIZE: " + embedding.length);
    }

    /**
     * 🧹 Limpeza de cache expirado
     */
    @Transactional
    public int cleanExpired() {
        return repository.deleteExpired(LocalDateTime.now());
    }

    // =========================

    /**
     * 🔢 Cosine similarity
     */
    private double cosine(float[] a, float[] b) {
        double dot = 0, na = 0, nb = 0;

        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }

        return dot / (Math.sqrt(na) * Math.sqrt(nb));
    }

    /**
     * 🔥 float[] → "[0.1,0.2,...]"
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

    /**
     * 🎯 Classe auxiliar para ranking
     */
    private static class Scored {
        ResponseCacheEntry entry;
        double score;

        Scored(ResponseCacheEntry e, double s) {
            this.entry = e;
            this.score = s;
        }
    }
}