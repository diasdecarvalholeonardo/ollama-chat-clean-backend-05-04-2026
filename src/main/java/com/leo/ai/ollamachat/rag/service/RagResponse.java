package com.leo.ai.ollamachat.rag.service;

import com.leo.ai.ollamachat.rag.dto.SourceInfo;
import com.leo.ai.ollamachat.rag.metrics.RagMetrics;
import org.springframework.ai.document.Document;

import java.util.List;

/**
 * Resposta final do pipeline RAG
 * Compatível com:
 * - endpoints REST
 * - debug
 * - observabilidade
 * - produto (confidence + sources)
 */
public class RagResponse {

    private String answer;
    private List<Document> documents;
    private RagMetrics metrics;

    // 🔥 NOVO (produto)
    private double confidence;
    private List<SourceInfo> sources;

    // =========================
    // CONSTRUTORES
    // =========================

    // Necessário para Jackson
    public RagResponse() {}

    // ✅ Construtor original (compatibilidade)
    public RagResponse(String answer, List<Document> documents, RagMetrics metrics) {
        this.answer = answer;
        this.documents = documents;
        this.metrics = metrics;
    }

    // 🔥 NOVO (resposta profissional)
    public RagResponse(String answer,
                       List<Document> documents,
                       RagMetrics metrics,
                       double confidence,
                       List<SourceInfo> sources) {

        this.answer = answer;
        this.documents = documents;
        this.metrics = metrics;
        this.confidence = confidence;
        this.sources = sources;
    }

    // 🔥 Simplificado (fallback)
    public RagResponse(String answer, RagMetrics metrics) {
        this.answer = answer;
        this.metrics = metrics;
    }

    // =========================
    // GETTERS
    // =========================

    public String getAnswer() {
        return answer;
    }

    public List<Document> getDocuments() {
        return documents;
    }

    public RagMetrics getMetrics() {
        return metrics;
    }

    public double getConfidence() {
        return confidence;
    }

    public List<SourceInfo> getSources() {
        return sources;
    }

    // =========================
    // SETTERS
    // =========================

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public void setDocuments(List<Document> documents) {
        this.documents = documents;
    }

    public void setMetrics(RagMetrics metrics) {
        this.metrics = metrics;
    }

    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }

    public void setSources(List<SourceInfo> sources) {
        this.sources = sources;
    }

    // =========================
    // HELPERS (🔥 PRODUÇÃO)
    // =========================

    /**
     * Verifica se há fontes estruturadas
     */
    public boolean hasSources() {
        return sources != null && !sources.isEmpty();
    }

    /**
     * Quantidade de fontes
     */
    public int getSourceCount() {
        return sources != null ? sources.size() : 0;
    }

    /**
     * Verifica se há métricas
     */
    public boolean hasMetrics() {
        return metrics != null;
    }

    /**
     * 🔥 Resposta veio do RAG
     */
    public boolean isFromRag() {
        return hasSources();
    }

    /**
     * 🔥 Resposta rápida
     */
    public boolean isFast() {
        return metrics != null && metrics.isFastResponse();
    }

    /**
     * 🔥 Resposta confiável
     */
    public boolean isReliable() {
        return hasSources() &&
               metrics != null &&
               metrics.isGoodRetrieval() &&
               confidence > 0.7;
    }

    // =========================
    // DEBUG / LOG
    // =========================

    @Override
    public String toString() {
        return "RagResponse{" +
                "answerLength=" + (answer != null ? answer.length() : 0) +
                ", documents=" + (documents != null ? documents.size() : 0) +
                ", sources=" + getSourceCount() +
                ", confidence=" + confidence +
                ", hasMetrics=" + hasMetrics() +
                ", metrics=" + metrics +
                '}';
    }
}