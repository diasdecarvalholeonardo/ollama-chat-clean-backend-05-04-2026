package com.leo.ai.ollamachat.rag.dto;

import java.util.List;

public class RagExplainabilityResponse {

    // =====================================================
    // 🔹 INPUT / QUERY
    // =====================================================
    private String question;
    private List<String> queries;

    // =====================================================
    // 🔹 PIPELINE DEBUG
    // =====================================================
    private List<ChunkDebug> retrieved;
    private List<ChunkDebug> reranked;

    // =====================================================
    // 🔹 LLM CONTEXT
    // =====================================================
    private String context;
    private String prompt;

    // =====================================================
    // 🔹 OUTPUT
    // =====================================================
    private String answer;
    private double confidence;

    // =====================================================
    // 🔹 GETTERS & SETTERS
    // =====================================================

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public List<String> getQueries() {
        return queries;
    }

    public void setQueries(List<String> queries) {
        this.queries = queries;
    }

    public List<ChunkDebug> getRetrieved() {
        return retrieved;
    }

    public void setRetrieved(List<ChunkDebug> retrieved) {
        this.retrieved = retrieved;
    }

    public List<ChunkDebug> getReranked() {
        return reranked;
    }

    public void setReranked(List<ChunkDebug> reranked) {
        this.reranked = reranked;
    }

    public String getContext() {
        return context;
    }

    public void setContext(String context) {
        this.context = context;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public double getConfidence() {
        return confidence;
    }

    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }
}