package com.enerlytics.usageservice.client;

import com.enerlytics.usageservice.dto.DeviceDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class DeviceClient {

    private final RestClient restClient;

    public DeviceClient(
            RestClient.Builder builder,
            @Value("${device.service.url}") String baseUrl
    ) {
        this.restClient = builder
                .baseUrl(baseUrl)
                .build();
    }

    public DeviceDto getDeviceById(Long deviceId) {
        return restClient.get()
                .uri("/{deviceId}", deviceId)
                .retrieve()
                .body(DeviceDto.class);
    }

    public List<DeviceDto> getAllDevicesForUser(Long userId) {
        List<DeviceDto> devices = restClient.get()
                .uri("/user/{userId}", userId)
                .retrieve()
                .body(new ParameterizedTypeReference<List<DeviceDto>>() {});

        return devices == null ? List.of() : devices;
    }
}