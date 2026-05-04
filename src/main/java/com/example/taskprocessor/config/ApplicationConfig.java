package com.example.taskprocessor.config;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({TaskKafkaProperties.class, WorkerProperties.class})
public class ApplicationConfig {

    @Bean(destroyMethod = "shutdown")
    public ExecutorService taskExecutor(WorkerProperties workerProperties) {
        return new ThreadPoolExecutor(
                workerProperties.poolSize(),
                workerProperties.poolSize(),
                0L,
                TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>()
        );
    }
}
