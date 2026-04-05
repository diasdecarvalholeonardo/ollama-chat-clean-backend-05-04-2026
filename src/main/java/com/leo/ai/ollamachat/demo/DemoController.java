package com.leo.ai.ollamachat.demo;

import com.leo.ai.ollamachat.ingestion.service.PdfUploadService;
import com.leo.ai.ollamachat.rag.service.RagService;
import com.leo.ai.ollamachat.rag.service.RagResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/demo")
public class DemoController {

    private final RagService ragService;
    private final PdfUploadService pdfUploadService;

    public DemoController(RagService ragService,
                          PdfUploadService pdfUploadService) {
        this.ragService = ragService;
        this.pdfUploadService = pdfUploadService;
    }

    /**
     * 🔗 Endpoint para abrir a UI
     */
    @GetMapping("/catering")
    public String catering() {
        return "forward:/catering/index.html";
    }

    /**
     * 📄 Upload de PDF
     */

    @PostMapping("/ask")
    public RagResponse ask(@RequestBody Map<String, String> request) {

        String question = request.get("question");

        if (question == null || question.isBlank()) {
            throw new RuntimeException("❌ Question is required");
        }

        System.out.println("❓ Pergunta recebida: " + question);

        return ragService.ask(question);
    }
}