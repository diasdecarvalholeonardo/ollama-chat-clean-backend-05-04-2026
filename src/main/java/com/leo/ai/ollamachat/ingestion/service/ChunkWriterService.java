package com.leo.ai.ollamachat.ingestion.service;

import com.leo.ai.ollamachat.domain.document.DocumentChunk;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ChunkWriterService {

    private final JdbcTemplate jdbcTemplate;

    public ChunkWriterService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // 🔵 NOVO PADRÃO
    public void saveChunk(DocumentChunk doc) {

        if (doc == null) {
            throw new IllegalArgumentException("DocumentChunk não pode ser nulo");
        }

        saveChunk(
            doc.getContent(),
            doc.getEmbedding(), // ✅ agora compatível
            doc.getChunkIndex(),
            doc.getSource(),
            doc.getDocumentId()
        );
    }

    // 🟢 PADRÃO ALINHADO COM PGVECTOR
    public void saveChunk(String content,
                          String embedding,
                          int chunkIndex,
                          String source,
                          String documentId) {

        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Content vazio");
        }

        if (embedding == null || embedding.isBlank()) {
            throw new IllegalArgumentException("Embedding inválido");
        }

        if (documentId == null || documentId.isBlank()) {
            throw new IllegalArgumentException("DocumentId inválido");
        }

        UUID documentUuid;
        try {
            documentUuid = UUID.fromString(documentId);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("DocumentId não é um UUID válido: " + documentId, e);
        }

        jdbcTemplate.update("""
        	    INSERT INTO document_chunk 
        	    (id, content, embedding, chunk_index, source, document_id)
        	    VALUES (?, ?, ?::vector, ?, ?, ?)
        	""",
        	    UUID.randomUUID(),
        	    content,
        	    embedding, // String "[0.1,0.2,...]"
        	    chunkIndex,
        	    source,
        	    documentUuid
        	);
    }
}