package com.leo.ai.ollamachat.rag.dto;

/**
 * Representa uma fonte usada na resposta RAG
 * Compatível com versão anterior + suporte a URL (frontend clicável)
 */
public class SourceInfo {

    private int id;
    private String source;
    private double score;

    // 🔥 NOVO (não quebra nada existente)
    private String url;

    // =========================
    // CONSTRUTORES
    // =========================

    // ✅ Necessário para Jackson
    public SourceInfo() {}

    // ✅ Construtor ORIGINAL (mantido para compatibilidade)
    public SourceInfo(int id, String source, double score) {
        this.id = id;
        this.source = source;
        this.score = score;
    }

    // 🔥 NOVO (com URL)
    public SourceInfo(int id, String source, double score, String url) {
        this.id = id;
        this.source = source;
        this.score = score;
        this.url = url;
    }

    // =========================
    // GETTERS
    // =========================

    public int getId() {
        return id;
    }

    public String getSource() {
        return source;
    }

    public double getScore() {
        return score;
    }

    public String getUrl() {
        return url;
    }

    // =========================
    // SETTERS
    // =========================

    public void setId(int id) {
        this.id = id;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    // =========================
    // HELPERS (🔥 PRODUTO)
    // =========================

    /**
     * Verifica se possui link válido
     */
    public boolean hasUrl() {
        return url != null && !url.isBlank();
    }

    /**
     * Tipo da fonte (PDF, WEB, CACHE, etc)
     */
    public String getType() {

        if (source == null) return "UNKNOWN";

        if (source.startsWith("http")) return "WEB";
        if (source.equalsIgnoreCase("CACHE")) return "CACHE";
        if (source.toLowerCase().endsWith(".pdf")) return "PDF";

        return "FILE";
    }

    /**
     * Score formatado (%)
     */
    public String getFormattedScore() {
        return String.format("%.1f%%", score * 100);
    }

    // =========================
    // DEBUG
    // =========================

    @Override
    public String toString() {
        return "SourceInfo{" +
                "id=" + id +
                ", source='" + source + '\'' +
                ", score=" + score +
                ", url='" + url + '\'' +
                '}';
    }
}