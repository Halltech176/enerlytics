package com.enerlytics.insightservice.client;

import com.enerlytics.insightservice.dto.UsageDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class UsageClient {

    private final String baseUrl;
    private final RestClient restClient;

    public UsageClient(@Value("${usage.service.url}") String baseUrl, RestClient.Builder builder){
        this.baseUrl = baseUrl;
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public UsageDto getXDaysUsageForUser(Long userId, int days){
        String url = UriComponentsBuilder.fromUriString(baseUrl)
                .path("/{userId}")
                .queryParam("days", days)
                .buildAndExpand(userId)
                .toUriString();

        ResponseEntity<UsageDto> response = restClient.get().uri(url).retrieve().toEntity(UsageDto.class);

        return response.getBody();
    }

}
