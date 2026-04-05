package com.leo.ai.ollamachat.domain.rag;

import jakarta.persistence.*;

@Entity
@Table(name = "rag_document")
public class RagDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String content;

    private String source;

    @Column(name = "chunk_index")
    private int chunkIndex;

    // 🔥 IMPORTANTE: pgvector
    @Column(columnDefinition = "vector(768)")
    private float[] embedding;

    // 🔹 Construtor padrão (JPA exige)
    protected RagDocument() {}

    // 🔥 Construtor principal (use esse!)
    public RagDocument(String content, String source, int chunkIndex, float[] embedding) {
        this.content = content;
        this.source = source;
        this.chunkIndex = chunkIndex;
        this.embedding = embedding;
    }

    // GETTERS (sem setters)
    public Long getId() {
        return id;
    }

    public String getContent() {
        return content;
    }

    public String getSource() {
        return source;
    }

    public int getChunkIndex() {
        return chunkIndex;
    }

    public float[] getEmbedding() {
        return embedding;
    }
}