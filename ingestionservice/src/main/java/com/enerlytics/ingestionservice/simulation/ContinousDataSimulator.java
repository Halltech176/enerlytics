package com.enerlytics.ingestionservice.simulation;

import com.enerlytics.ingestionservice.dto.EnergyUsageDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Component
@ConditionalOnProperty(
        prefix = "simulation",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = false
)
public class ContinousDataSimulator implements CommandLineRunner {

    private final RestClient restClient;

    @Value("${simulation.device-ids-url}")
    private String deviceIdsUrl;

    @Value("${simulation.requests-per-interval}")
    private int requestsPerInterval;

    @Value("${simulation.endpoint}")
    private String ingestionEndpoint;

    public ContinousDataSimulator(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public void run(String... args) {
        log.info("ContinuousDataSimulator started...");
    }

    @Scheduled(fixedRateString = "${simulation.interval-ms}")
    public void sendMockData() {
        Long[] deviceIds = restClient.get().uri(deviceIdsUrl).retrieve().body(Long[].class);
        if (deviceIds == null || deviceIds.length == 0) {
            log.debug("No assigned devices available for simulation");
            return;
        }

        var random = ThreadLocalRandom.current();

        for (int i = 0; i < requestsPerInterval; i++) {

            EnergyUsageDto dto = EnergyUsageDto.builder()
                    .deviceId(deviceIds[random.nextInt(deviceIds.length)])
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

                log.debug("Sent mock data: {}", dto);

            } catch (Exception e) {

                log.error("Failed to send data: {}", dto, e);
            }
        }
    }
}