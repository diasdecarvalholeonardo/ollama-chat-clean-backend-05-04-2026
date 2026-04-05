package com.leo.ai.ollamachat.embedding.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class EmbeddingService {

    private static final Logger log = LoggerFactory.getLogger(EmbeddingService.class);

    private static final int EXPECTED_DIMENSION = 768;

    private final EmbeddingModel embeddingModel;

    public EmbeddingService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    /**
     * Gera embedding real usando Spring AI (Ollama)
     * Possui fallback opcional para evitar quebra do pipeline
     */
    public float[] generateEmbedding(String text) {

        long start = System.currentTimeMillis();

        try {
            float[] embedding = embeddingModel.embed(text);

            validateEmbedding(embedding);

            long end = System.currentTimeMillis();

            log.info("🧠 Embedding gerado | dimensão={} | tempo={} ms",
                    embedding.length, (end - start));

            return embedding;

        } catch (Exception e) {

            log.error("❌ Falha ao gerar embedding. Ativando fallback.", e);

            // 🔥 fallback (evita quebrar ingestão)
            float[] fallback = generateFallbackEmbedding();

            log.warn("⚠️ Embedding fallback gerado");

            return fallback;
        }
    }

    /**
     * Valida integridade do embedding
     */
    private void validateEmbedding(float[] embedding) {

        if (embedding == null || embedding.length == 0) {
            throw new IllegalStateException("Embedding vazio retornado pelo modelo");
        }

        if (embedding.length != EXPECTED_DIMENSION) {
            throw new IllegalStateException(
                    "Dimensão do embedding inválida. Esperado: "
                            + EXPECTED_DIMENSION + ", recebido: " + embedding.length
            );
        }
    }

    /**
     * Fallback simples (modo degradado)
     */
    private float[] generateFallbackEmbedding() {

        float[] vector = new float[EXPECTED_DIMENSION];
        Random rand = new Random();

        for (int i = 0; i < vector.length; i++) {
            vector[i] = rand.nextFloat();
        }

        return vector;
    }
}