package com.leads.infrastructure.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class AppConfig {

    private static final int CORE_POOL_SIZE = 4;
    private static final int MAX_POOL_SIZE = 8;
    private static final int QUEUE_CAPACITY = 100;
    private static final String THREAD_NAME_PREFIX = "lote-processor-";

    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(CORE_POOL_SIZE);
        executor.setMaxPoolSize(MAX_POOL_SIZE);
        executor.setQueueCapacity(QUEUE_CAPACITY);
        executor.setThreadNamePrefix(THREAD_NAME_PREFIX);
        executor.initialize();
        return executor;
    }

    @Bean
    public NewTopic loteIniciadoTopic() {
        return TopicBuilder.name("lote.iniciado")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic loteChunkConcluidoTopic() {
        return TopicBuilder.name("lote.chunk.concluido")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic loteFinalizadoTopic() {
        return TopicBuilder.name("lote.finalizado")
                .partitions(3)
                .replicas(1)
                .build();
    }
}
