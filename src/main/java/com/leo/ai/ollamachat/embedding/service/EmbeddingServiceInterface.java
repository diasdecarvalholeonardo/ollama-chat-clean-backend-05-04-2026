package com.leo.ai.ollamachat.embedding.service;

import java.util.List;

public interface EmbeddingServiceInterface {

    /** Gera embedding único para um texto */
    float[] embed(String text);

    /** Gera embedding único (alias) */
    float[] generateEmbedding(String text);

    /** Gera embeddings para múltiplos textos */
    List<float[]> generateEmbeddings(List<String> texts);
}
