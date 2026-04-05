package com.leo.ai.ollamachat.repository;

import com.leo.ai.ollamachat.domain.document.DocumentChunk;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentChunkRepository extends JpaRepository<DocumentChunk, Long> {

    // =========================================================
    // 🔎 BUSCA VETORIAL (LEGADO - MANTIDA)
    // =========================================================
    /**
     * ⚠️ Usa distância euclidiana (<->)
     * Mantida para compatibilidade com código existente
     */
    @Query(value = """
        SELECT *
        FROM agent_knowledge_base
        ORDER BY embedding <-> (:embedding)::vector(768)
        LIMIT :limit
    """, nativeQuery = true)
    List<DocumentChunk> findTopSimilar(
            @Param("embedding") String embedding,
            @Param("limit") int limit
    );

    // =========================================================
    // 🚀 BUSCA VETORIAL MODERNA (RECOMENDADA)
    // =========================================================
    /**
     * 🔥 Cosine similarity + score normalizado (0–1)
     * ✔ Melhor para RAG
     * ✔ Já retorna score pronto
     */
    @Query(value = """
        SELECT *,
               1 - (embedding <=> CAST(:embedding AS vector(768))) AS score
        FROM agent_knowledge_base
        ORDER BY embedding <=> CAST(:embedding AS vector(768))
        LIMIT :topK
    """, nativeQuery = true)
    List<Object[]> searchSimilarWithScore(
            @Param("embedding") String embedding,
            @Param("topK") int topK
    );

    // =========================================================
    // 💾 INSERT NATIVO (MANTIDO)
    // =========================================================
    /**
     * 🔥 Usado no pipeline de ingestão
     * Mantido exatamente como você já validou
     */
    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO agent_knowledge_base (content, embedding)
        VALUES (:content, :embedding)
    """, nativeQuery = true)
    void saveNative(
            @Param("content") String content,
            @Param("embedding") Object embedding
    );

}