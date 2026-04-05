package com.leo.ai.ollamachat.ingestion.orchestrator;

import com.leo.ai.ollamachat.ingestion.service.IngestionAsyncService;
import org.springframework.stereotype.Service;

@Service
public class IngestionOrchestrator {

    private final IngestionAsyncService asyncService;

    public IngestionOrchestrator(IngestionAsyncService asyncService) {
        this.asyncService = asyncService;
    }

    public void ingest(String filePath) {
        asyncService.processAsync(filePath); // ✅ PROXY
    }
}
