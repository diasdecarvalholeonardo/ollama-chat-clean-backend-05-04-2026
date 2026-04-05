package com.leo.ai.ollamachat.demo;

import com.leo.ai.ollamachat.ingestion.service.IngestionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Controller responsável por:
 * 1️⃣ Receber uploads de arquivos PDF
 * 2️⃣ Salvar localmente
 * 3️⃣ Disparar ingestão assíncrona
 * 4️⃣ Fornecer status de processamento
 * 5️⃣ Garantir que "Documento pronto!" só seja exibido após finalização
 */
@RestController
@RequestMapping("/demo")
public class UploadController {

    private final IngestionService ingestionService;
    private static final String UPLOAD_DIR = "uploads";

    public UploadController(IngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    /**
     * Endpoint para upload de arquivo.
     * Salva localmente e dispara ingestão assíncrona.
     */
    @PostMapping("/upload")
    public ResponseEntity<String> upload(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body("❌ Arquivo vazio");
        }

        try {
            // Cria pasta uploads se não existir
            Path uploadPath = Paths.get(UPLOAD_DIR);
            Files.createDirectories(uploadPath);

            // Nome seguro do arquivo
            String fileName = Path.of(file.getOriginalFilename()).getFileName().toString();
            Path filePath = uploadPath.resolve(fileName);

            // Salva o arquivo
            Files.write(filePath, file.getBytes());
            System.out.println("📄 Arquivo salvo em: " + filePath);

            // Dispara ingestão assíncrona
            ingestionService.ingestPdfAsync(filePath.toString());

            // Retorna status inicial de processamento
            return ResponseEntity.ok(
                    "🚀 Upload realizado com sucesso!\n" +
                    "📄 Arquivo: " + fileName + "\n" +
                    "⚙️ Processamento iniciado em background. Use /demo/status?fileName=" + fileName + " para verificar."
            );

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body("❌ Erro ao processar arquivo: " + e.getMessage());
        }
    }
  
    /**
     * Endpoint para verificar status da ingestão.
     * Retorna "Documento pronto!" somente após ingestão completa.
     */
    @GetMapping("/status")
    public ResponseEntity<String> ingestionStatus(@RequestParam("fileName") String fileName) {
        boolean processing = ingestionService.isProcessing(fileName);
        String message = processing
                ? "⚙️ Arquivo '" + fileName + "' ainda está sendo processado..."
                : "✅ Documento '" + fileName + "' pronto!";
        return ResponseEntity.ok(message);
    }
}