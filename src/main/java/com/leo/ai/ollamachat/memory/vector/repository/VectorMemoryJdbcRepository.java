package com.leo.ai.ollamachat.memory.vector.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class VectorMemoryJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    public VectorMemoryJdbcRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void insert(String sessionId, String content, float[] embedding) {

        String vector = toPgVector(embedding);

        System.out.println("💾 Salvando embedding (primeiros 5 valores): "
                + vector.substring(0, Math.min(50, vector.length())));

        String sql = """
            INSERT INTO vector_memory (session_id, content, embedding)
            VALUES (?, ?, ?::vector)
        """;

        jdbcTemplate.update(sql, sessionId, content, vector);
    }

    // 🔥 Conversão correta
    private String toPgVector(float[] embedding) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < embedding.length; i++) {
            sb.append(embedding[i]);
            if (i < embedding.length - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }
}
