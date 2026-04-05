package com.leo.ai.ollamachat.chat;

import com.leo.ai.ollamachat.chat.dto.ChatRequest;
import com.leo.ai.ollamachat.chat.dto.ChatResponse;
import com.leo.ai.ollamachat.rag.service.RagChatService;
import com.leo.ai.ollamachat.rag.service.RagService;
import com.leo.ai.ollamachat.rag.service.RagResponse;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    private final RagChatService ragChatService;
    private final RagService ragService;

    public ChatController(RagChatService ragChatService,
                          RagService ragService) {
        this.ragChatService = ragChatService;
        this.ragService = ragService;
    }

    /**
     * 🔹 Endpoint de diagnóstico
     */
    @GetMapping("/ping")
    public Object ping() {
        return java.util.Map.of(
                "status", "OK",
                "message", "Backend está ativo e recebendo requisições!"
        );
    }

    /**
     * 🧪 Endpoint de teste
     */
    @GetMapping("/test")
    public Object test() {
        return java.util.Map.of(
                "message", "✅ Backend está respondendo corretamente."
        );
    }

    /**
     * 🔥 CHAT PRINCIPAL (via JSON - frontend)
     */
    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {

        if (request.getMessage() == null || request.getMessage().isBlank()) {
            return new ChatResponse("⚠️ A mensagem não pode estar vazia.", null);
        }

        try {
            return ragChatService.chat(request);
        } catch (Exception e) {
            return new ChatResponse("❌ Erro: " + e.getMessage(), null);
        }
    }

    /**
     * 🔥 NOVO: CHAT RÁPIDO VIA QUERY (debug / curl / browser)
     * Ex: /api/chat/ask?q=O que é RAG
     */
    @GetMapping("/ask")
    public Object ask(@RequestParam("q") String question,
                      @RequestParam(defaultValue = "3") int topK,
                      @RequestParam(defaultValue = "false") boolean debug) {

        if (question == null || question.isBlank()) {
            return java.util.Map.of("error", "Pergunta não pode ser vazia");
        }

        try {
            RagResponse response = ragService.ask(question, topK, debug);

            return java.util.Map.of(
                    "question", question,
                    "answer", response.getAnswer(),
                    "confidence", response.getConfidence(),
                    "sources", response.getSources()
            );

        } catch (Exception e) {
            return java.util.Map.of(
                    "error", e.getMessage()
            );
        }
    }
}