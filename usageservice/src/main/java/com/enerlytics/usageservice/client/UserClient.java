package com.enerlytics.usageservice.client;

import com.enerlytics.usageservice.dto.UserDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class UserClient {

    private final RestClient restClient;

    public UserClient(
            RestClient.Builder builder,
            @Value("${user.service.url}") String baseUrl
    ) {
        this.restClient = builder
                .baseUrl(baseUrl)
                .build();
    }

    public UserDto getUserById(Long userId) {
        return restClient.get()
                .uri("/{userId}", userId)
                .retrieve()
                .body(UserDto.class);
    }
}