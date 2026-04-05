package com.leo.ai.ollamachat.domain.document;

import jakarta.persistence.*;

@Entity
@Table(name = "document_chunk") // 🔥 alinhar com seu SQL real
public class DocumentChunk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    /**
     * 🔥 FORMATO REAL NO BANCO (pgvector)
     */
    @Column(name = "embedding", columnDefinition = "vector(768)")
    private String embedding;

    /**
     * 🔥 USO EM MEMÓRIA (NÃO PERSISTE)
     */
    @Transient
    private float[] embeddingArray;

    @Column(name = "chunk_index")
    private Integer chunkIndex;

    @Column(name = "document_id")
    private String documentId;

    @Column(name = "source")
    private String source;

    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata;

    @Column(name = "retrieval_score")
    private Double retrievalScore;

    @Column(name = "rerank_score")
    private Double rerankScore;

    @Column(name = "final_score")
    private Double finalScore;

    @Transient
    private Double score;

    public DocumentChunk() {}

    // =========================
    // 🔥 ID
    // =========================
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    // =========================
    // 🔥 EMBEDDING (CORE)
    // =========================

    /**
     * 🔥 Entrada principal (pipeline → banco)
     */
    public void setEmbedding(float[] embeddingArray) {
        this.embeddingArray = embeddingArray;

        if (embeddingArray != null) {
            this.embedding = toPgVector(embeddingArray);
        }
    }

    /**
     * 🔥 Quando vem do banco
     */
    public void setEmbedding(String embedding) {
        this.embedding = embedding;
    }

    /**
     * 🔥 Para persistência
     */
    public String getEmbedding() {
        return embedding;
    }

    /**
     * 🔥 Para uso no pipeline (ML / similarity)
     */
    public float[] getEmbeddingArray() {
        return embeddingArray;
    }

    /**
     * 🔥 HELPER CENTRAL (pgvector format)
     */
    public static String toPgVector(float[] embedding) {

        StringBuilder sb = new StringBuilder();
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

    // =========================
    // 🔥 SCORE (RAG)
    // =========================
    public double getScore() {

        if (score != null) return score;
        if (finalScore != null) return finalScore;
        if (rerankScore != null) return rerankScore;
        if (retrievalScore != null) return retrievalScore;

        return 0.0;
    }

    public void setScore(double score) {
        this.score = score;
        this.finalScore = score;
    }

    // =========================
    // 🔹 GETTERS / SETTERS
    // =========================

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Integer getChunkIndex() { return chunkIndex; }
    public void setChunkIndex(Integer chunkIndex) { this.chunkIndex = chunkIndex; }

    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getMetadata() { return metadata; }
    public void setMetadata(String metadata) { this.metadata = metadata; }

    public Double getRetrievalScore() { return retrievalScore; }
    public void setRetrievalScore(Double retrievalScore) { this.retrievalScore = retrievalScore; }

    public Double getRerankScore() { return rerankScore; }
    public void setRerankScore(Double rerankScore) { this.rerankScore = rerankScore; }

    public Double getFinalScore() { return finalScore; }
    public void setFinalScore(Double finalScore) { this.finalScore = finalScore; }

    // =========================
    // 🔥 DEBUG
    // =========================
    @Override
    public String toString() {
        return "DocumentChunk{" +
                "id=" + id +
                ", score=" + getScore() +
                ", source='" + source + '\'' +
                '}';
    }
}