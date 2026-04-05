package com.leo.ai.ollamachat.ingestion.service;

import com.leo.ai.ollamachat.domain.document.DocumentChunk;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class BatchWriterService {

    @PersistenceContext
    private EntityManager em;

    @Transactional
    public void saveAll(List<DocumentChunk> chunks) {

        int batchSize = 50;

        for (int i = 0; i < chunks.size(); i++) {
            em.persist(chunks.get(i));

            if (i % batchSize == 0) {
                em.flush();
                em.clear();
            }
        }

        em.flush();
        em.clear();
    }
}
