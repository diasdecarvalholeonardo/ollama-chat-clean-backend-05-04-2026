package com.leo.ai.ollamachat.rag.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChunkDebug {

    private String content;
    private Double retrievalScore;
    private Double rerankScore;
    private Double finalScore;    
    private double score;// 🔹 Score final (ranking após pipeline)
    private String source;

    // 🔥 Explainability avançado
    private double originalScore;     // antes de normalizar / rerank
    private double normalizedScore;   // após normalização

    private Integer rank; // permite null
    private String id;

    // 🔥 NOVO → classificação da fonte (WEB, PDF, CACHE, DB)
    private String type;

    // =========================
    // CONSTRUTORES
    // =========================

    public ChunkDebug() {}

    public ChunkDebug(String content, double score, String source) {
        this.content = content;
        this.score = score;
        this.source = source;
    }

    public ChunkDebug(String content, double score, String source, Integer rank) {
        this.content = content;
        this.score = score;
        this.source = source;
        this.rank = rank;
    }

    public ChunkDebug(String content, double score, String source, Integer rank, String id) {
        this.content = content;
        this.score = score;
        this.source = source;
        this.rank = rank;
        this.id = id;
    }

    // =========================
    // GETTERS & SETTERS
    // =========================

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public double getOriginalScore() {
        return originalScore;
    }

    public void setOriginalScore(double originalScore) {
        this.originalScore = originalScore;
    }

    public double getNormalizedScore() {
        return normalizedScore;
    }

    public void setNormalizedScore(double normalizedScore) {
        this.normalizedScore = normalizedScore;
    }

    public Integer getRank() {
        return rank;
    }

    public void setRank(Integer rank) {
        this.rank = rank;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    // 🔥 NOVO (RESOLVE SEU ERRO)
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Double getRetrievalScore() { return retrievalScore; }
    public void setRetrievalScore(Double retrievalScore) { this.retrievalScore = retrievalScore; }

    public Double getRerankScore() { return rerankScore; }
    public void setRerankScore(Double rerankScore) { this.rerankScore = rerankScore; }

    public Double getFinalScore() { return finalScore; }
    public void setFinalScore(Double finalScore) { this.finalScore = finalScore; }
    
    // =========================
    // DEBUG STRING (LOG)
    // =========================

    @Override
    public String toString() {
        return "ChunkDebug{" +
                "id='" + id + '\'' +
                ", type='" + type + '\'' +
                ", score=" + score +
                ", originalScore=" + originalScore +
                ", normalizedScore=" + normalizedScore +
                ", rank=" + rank +
                ", source='" + source + '\'' +
                '}';
    }
}