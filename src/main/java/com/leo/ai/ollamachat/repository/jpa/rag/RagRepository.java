package com.leo.ai.ollamachat.repository.jpa.rag;

import com.leo.ai.ollamachat.domain.rag.RagDocument;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface RagRepository extends JpaRepository<RagDocument, Long> {

    // =========================================================
    // 🔥 INSERT COM CAST (RESOLVE O PROBLEMA DO PGVECTOR)
    // =========================================================
    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO rag_document (content, source, chunk_index, embedding)
        VALUES (:content, :source, :chunkIndex, CAST(:embedding AS vector))
    """, nativeQuery = true)
    void insertChunk(
            @Param("content") String content,
            @Param("source") String source,
            @Param("chunkIndex") int chunkIndex,
            @Param("embedding") String embedding
    );

    // =========================================================
    // 🔥 BUSCA VETORIAL (SEU MÉTODO ORIGINAL MANTIDO)
    // =========================================================
    @Query(value = """
        SELECT *
        FROM rag_document
        ORDER BY embedding <-> CAST(:embedding AS vector)
        LIMIT :topK
    """, nativeQuery = true)
    List<RagDocument> findTopKSimilar(
            @Param("embedding") String embedding,
            @Param("topK") int topK
    );

    // =========================================================
    // 🔥 (OPCIONAL) VERSÃO COM COSINE (MELHOR PARA LLM)
    // =========================================================
    @Query(value = """
        SELECT *
        FROM rag_document
        ORDER BY embedding <=> CAST(:embedding AS vector)
        LIMIT :topK
    """, nativeQuery = true)
    List<RagDocument> findTopKSimilarCosine(
            @Param("embedding") String embedding,
            @Param("topK") int topK
    );
}