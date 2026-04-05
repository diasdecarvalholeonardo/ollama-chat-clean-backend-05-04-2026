package com.leo.ai.ollamachat.rag.util;

public class ChunkSourceClassifier {

    public static ChunkSourceType classify(String source, Object id) {

        if (id != null) {
            return ChunkSourceType.DB;
        }

        if (source == null || source.isBlank()) {
            return ChunkSourceType.UNKNOWN;
        }

        String s = source.toLowerCase();

        // 🔥 CACHE
        if (s.contains("cache")) {
            return ChunkSourceType.CACHE;
        }

        // 🔥 WEB
        if (s.contains("http") || s.contains("www")) {
            return ChunkSourceType.WEB;
        }

        // 🔥 PDF
        if (s.endsWith(".pdf") || s.contains("pdf")) {
            return ChunkSourceType.PDF;
        }

        // 🔥 fallback inteligente
        return ChunkSourceType.UNKNOWN;
    }
}
