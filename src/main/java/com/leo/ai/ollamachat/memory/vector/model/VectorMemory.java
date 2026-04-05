package com.leo.ai.ollamachat.memory.vector.model;

import jakarta.persistence.*;

/**
 * Entidade de memória vetorial compatível com pgvector.
 * 
 * ✔ Usa tipo nativo vector(768) no PostgreSQL
 * ✔ Remove JSON (causava erro de cast)
 * ✔ Mantém compatibilidade com serviços existentes
 */
@Entity
@Table(name = "vector_memory")
public class VectorMemory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sessionId;

    @Column(columnDefinition = "text")
    private String content;

    /**
     * 🔥 Embedding real usando pgvector
     */
    @Column(columnDefinition = "vector(768)")
    private float[] embedding;

    // =========================
    // CONSTRUTORES
    // =========================

    /** Construtor padrão (JPA) */
    public VectorMemory() {}

    /** Construtor completo */
    public VectorMemory(String sessionId, String content, float[] embedding) {
        this.sessionId = sessionId;
        this.content = content;
        this.embedding = embedding;
    }

    // =========================
    // GETTERS
    // =========================

    public Long getId() {
        return id;
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getContent() {
        return content;
    }

    /**
     * 🔥 Mantido para compatibilidade com seu pipeline
     */
    public float[] getEmbedding() {
        return embedding;
    }

    // =========================
    // SETTERS
    // =========================

    public void setId(Long id) {
        this.id = id;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public void setContent(String content) {
        this.content = content;
    }

    /**
     * 🔥 Mantido igual ao seu código original
     */
    public void setEmbedding(float[] embedding) {
        this.embedding = embedding;
    }

    // =========================
    // DEBUG / COMPATIBILIDADE
    // =========================

    /**
     * 🔍 Método mantido para não quebrar logs antigos
     * (agora apenas converte em runtime)
     */
    public String getEmbeddingJson() {
        if (embedding == null) return null;

        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < embedding.length; i++) {
            sb.append(embedding[i]);
            if (i < embedding.length - 1) {
                sb.append(",");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}