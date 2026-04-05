package com.leo.ai.ollamachat.cache.response;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ResponseCacheRepository
        extends JpaRepository<ResponseCacheEntry, Long> {

    /**
     * 🔎 Busca vetorial (mantida - já estava correta)
     */
    @Query(value = """
        SELECT * FROM response_cache
        ORDER BY embedding <-> (:embedding)::vector(768)
        LIMIT :k
    """, nativeQuery = true)
    List<ResponseCacheEntry> findTopK(
            @Param("embedding") String embedding,
            @Param("k") int k
    );

    /**
     * 💾 INSERT CORRIGIDO (🔥 CORREÇÃO DEFINITIVA)
     *
     * ✔ Troca CAST(...) por ::vector
     * ✔ Evita problema de binding do Hibernate
     * ✔ Funciona com pgvector sem conflito de tipo
     */
    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO response_cache (query, context, response, embedding, expires_at)
        VALUES (:query, :context, :response, :embedding::vector, :expiresAt)
    """, nativeQuery = true)
    void saveNative(
            @Param("query") String query,
            @Param("context") String context,
            @Param("response") String response,
            @Param("embedding") String embedding,
            @Param("expiresAt") LocalDateTime expiresAt
    );

    /**
     * 🧹 Limpeza de cache (inalterada)
     */
    @Modifying
    @Transactional
    @Query("""
        DELETE FROM ResponseCacheEntry e
        WHERE e.expiresAt < :now
    """)
    int deleteExpired(@Param("now") LocalDateTime now);
}