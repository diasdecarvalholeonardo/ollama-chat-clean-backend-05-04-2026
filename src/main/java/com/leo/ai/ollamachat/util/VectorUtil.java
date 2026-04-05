package com.leo.ai.ollamachat.util;

public final class VectorUtil {

    private VectorUtil() {
        // Evita instanciação (classe utilitária)
    }

    /**
     * Converte float[] para formato aceito pelo pgvector
     * Exemplo: [0.1,0.2,0.3]
     */
    public static String toPgVector(float[] embedding) {

        if (embedding == null || embedding.length == 0) {
            throw new IllegalArgumentException("Embedding não pode ser null ou vazio");
        }

        StringBuilder sb = new StringBuilder(embedding.length * 8);
        sb.append("[");

        for (int i = 0; i < embedding.length; i++) {
            sb.append(embedding[i]);

            if (i < embedding.length - 1) {
                sb.append(",");
            }
        }

        sb.append("]");
        return sb.toString();
    }

    /**
     * Valida dimensão do embedding
     */
    public static void validateDimension(float[] embedding, int expectedSize) {

        if (embedding == null) {
            throw new IllegalArgumentException("Embedding é null");
        }

        if (embedding.length != expectedSize) {
            throw new IllegalArgumentException(
                    "Dimensão inválida: esperado=" + expectedSize +
                    ", recebido=" + embedding.length
            );
        }
    }

    /**
     * Normaliza vetor (útil para cosine similarity)
     */
    public static float[] normalize(float[] vector) {

        if (vector == null) return null;

        double norm = 0.0;

        for (float v : vector) {
            norm += v * v;
        }

        norm = Math.sqrt(norm);

        if (norm == 0) return vector;

        float[] normalized = new float[vector.length];

        for (int i = 0; i < vector.length; i++) {
            normalized[i] = (float) (vector[i] / norm);
        }

        return normalized;
    }
}
