package com.leo.ai.ollamachat.ingestion.status;

public class IngestionStatus {

    private boolean processing;
    private int totalChunks;
    private int processedChunks;

    public boolean isProcessing() {
        return processing;
    }

    public void setProcessing(boolean processing) {
        this.processing = processing;
    }

    public int getTotalChunks() {
        return totalChunks;
    }

    public void setTotalChunks(int totalChunks) {
        this.totalChunks = totalChunks;
    }

    public int getProcessedChunks() {
        return processedChunks;
    }

    public void setProcessedChunks(int processedChunks) {
        this.processedChunks = processedChunks;
    }

    public int getProgress() {
        if (totalChunks == 0) return 0;
        return (processedChunks * 100) / totalChunks;
    }
}