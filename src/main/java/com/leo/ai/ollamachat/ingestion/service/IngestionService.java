package com.leo.ai.ollamachat.ingestion.service;

import com.leo.ai.ollamachat.domain.rag.RagDocument;
import com.leo.ai.ollamachat.embedding.service.EmbeddingService;
import com.leo.ai.ollamachat.repository.jpa.rag.RagRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.Set;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class IngestionService {

    private static final Logger log = LoggerFactory.getLogger(IngestionService.class);

    private final Set<String> processingFiles = ConcurrentHashMap.newKeySet();

    private final RagRepository ragRepository;
    private final EmbeddingService embeddingService;

    public IngestionService(RagRepository ragRepository,
                            EmbeddingService embeddingService) {
        this.ragRepository = ragRepository;
        this.embeddingService = embeddingService;
    }

    /**
     * 📄 Ingestão assíncrona de PDF (pipeline real)
     */
    @Async
    public void ingestPdfAsync(String filePath) {

        String fileName = Path.of(filePath).getFileName().toString();
        processingFiles.add(fileName);

        long start = System.currentTimeMillis();

        try {
            log.info("📄 INÍCIO ingestão PDF: {}", fileName);

            // 🔥 TODO: substituir por extração real de PDF (PDFBox, etc)
            String fakeContent = "Conteúdo extraído do PDF " + fileName;

            List<String> chunks = chunkText(fakeContent);

            int index = 0;

            for (String chunk : chunks) {
                index++;

                log.info("🧩 {} CHUNK {} | tamanho={}", fileName, index, chunk.length());

                saveChunk(chunk, fileName, index);
            }

            long end = System.currentTimeMillis();

            log.info("🏁 FIM ingestão PDF: {} | tempo={} ms", fileName, (end - start));

        } catch (Exception e) {
            log.error("❌ Erro na ingestão de PDF {}", fileName, e);
        } finally {
            processingFiles.remove(fileName);
        }
    }

    /**
     * 🔎 Status de processamento
     */
    public boolean isProcessing(String fileName) {
        return processingFiles.contains(fileName);
    }

    /**
     * 🧠 Ingestão de TEXTO (RAG rápido)
     */
    public void ingestText(String content, String source) {

        processingFiles.add(source);

        long start = System.currentTimeMillis();

        try {
            log.info("🧠 INÍCIO ingestão TEXTO: {}", source);

            List<String> chunks = chunkText(content);

            int index = 0;

            for (String chunk : chunks) {
                index++;

                log.info("🧩 {} CHUNK {} | tamanho={}", source, index, chunk.length());

                saveChunk(chunk, source, index);
            }

            long end = System.currentTimeMillis();

            log.info("🏁 FIM ingestão TEXTO: {} | tempo={} ms", source, (end - start));

        } catch (Exception e) {
            log.error("❌ Erro ingestão texto {}", source, e);
        } finally {
            processingFiles.remove(source);
        }
    }

    /**
     * ✂️ Chunking simples (base do RAG)
     */
    private List<String> chunkText(String text) {

        int chunkSize = 500;
        List<String> chunks = new ArrayList<>();

        for (int i = 0; i < text.length(); i += chunkSize) {
            chunks.add(text.substring(i, Math.min(text.length(), i + chunkSize)));
        }

        return chunks;
    }

    /**
     * 💾 SALVAMENTO REAL DO RAG (CORE DO SISTEMA)
     */
    private void saveChunk(String chunk, String source, int index) {

        long start = System.currentTimeMillis();

        try {
            // 1️⃣ gerar embedding
            float[] embedding = embeddingService.generateEmbedding(chunk);

            // 2️⃣ converter para pgvector
            String embeddingStr = toPgVector(embedding);

            // 3️⃣ persistir com CAST (FORMA CORRETA)
            ragRepository.insertChunk(
                    chunk,
                    source,
                    index,
                    embeddingStr
            );

            long end = System.currentTimeMillis();

            log.info("💾 Chunk salvo | source={} | index={} | tempo={} ms",
                    source, index, (end - start));

        } catch (Exception e) {
            log.error("❌ Erro ao salvar chunk {}", index, e);
        }
    }
    
    private String toPgVector(float[] embedding) {

        StringBuilder sb = new StringBuilder("[");
        
        for (int i = 0; i < embedding.length; i++) {
            sb.append(embedding[i]);
            if (i < embedding.length - 1) {
                sb.append(",");
            }
        }

        sb.append("]");
        return sb.toString();
    }
    
}