package com.leo.ai.ollamachat.ingestion.status;

import org.springframework.stereotype.Service;

@Service
public class IngestionStatusService {

    private final IngestionStatus status = new IngestionStatus();

    public void start(int totalChunks) {
        status.setProcessing(true);
        status.setTotalChunks(totalChunks);
        status.setProcessedChunks(0);
    }

    public void increment() {
        status.setProcessedChunks(status.getProcessedChunks() + 1);
    }

    public void finish() {
        status.setProcessing(false);
    }

    public IngestionStatus getStatus() {
        return status;
    }
}
