package com.enerlytics.ingestionservice.simulation;

import com.enerlytics.ingestionservice.dto.EnergyUsageDto;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Component
public class ParallelDataSimulator implements CommandLineRunner {

    private final RestClient restClient;
    private final ExecutorService executorService;

    private final int parallelThreads;

    @Value("${simulation.requests-per-interval}")
    private int requestsPerInterval;

    @Value("${simulation.endpoint}")
    private String ingestionEndpoint;

    public ParallelDataSimulator(
            RestClient restClient,
            @Value("${simulation.parallel-threads}") int parallelThreads
    ) {
        this.restClient = restClient;
        this.parallelThreads = parallelThreads;
        this.executorService = Executors.newFixedThreadPool(parallelThreads);
    }

    @Override
    public void run(String... args) {
        log.info(
                "ParallelDataSimulator started with {} threads...",
                parallelThreads
        );
    }

    @Scheduled(fixedRateString = "${simulation.interval-ms}")
    public void sendMockData() {

        int batchSize = requestsPerInterval / parallelThreads;
        int remainder = requestsPerInterval % parallelThreads;

        for (int i = 0; i < parallelThreads; i++) {

            int requestsForThread =
                    batchSize + (i < remainder ? 1 : 0);

            executorService.submit(() -> {

                var random = ThreadLocalRandom.current();

                for (int j = 0; j < requestsForThread; j++) {

                    EnergyUsageDto dto = EnergyUsageDto.builder()
                            .deviceId(random.nextLong(1, 201))
                            .energyConsumed(
                                    Math.round(
                                            random.nextDouble(0.0, 2.0) * 100.0
                                    ) / 100.0
                            )
                            .timestamp(Instant.now())
                            .build();

                    try {

                        restClient.post()
                                .uri(ingestionEndpoint)
                                .contentType(MediaType.APPLICATION_JSON)
                                .body(dto)
                                .retrieve()
                                .toBodilessEntity();

                        log.info("Sent mock data: {}", dto);

                    } catch (Exception e) {

                        log.error("Failed to send data: {}", dto, e);
                    }
                }
            });
        }
    }

    @PreDestroy
    public void shutdown() {
        executorService.shutdown();
        log.info("ParallelDataSimulator shut down.");
    }
}