package com.leo.ai.ollamachat.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean(name = "ingestionExecutor")
    public Executor ingestionExecutor() {

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // 🔹 Baseado no seu (estável) + otimização controlada
        executor.setCorePoolSize(2);          // mantém leve (seu padrão)
        executor.setMaxPoolSize(8);           // mais throughput sem explodir DB
        executor.setQueueCapacity(200);       // fila maior (evita rejeição)

        // 🔹 Identificação de threads (mantido)
        executor.setThreadNamePrefix("INGEST-");

        // 🔥 PRODUÇÃO (ESSENCIAL)
        executor.setKeepAliveSeconds(60);     // threads extras morrem depois
        executor.setAllowCoreThreadTimeOut(true);

        // 🔥 Evita perda de tarefa quando pool está cheio
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());

        // 🔥 Shutdown GRACIOSO (CRÍTICO pro seu erro!)
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);

        executor.initialize();

        return executor;
    }
}