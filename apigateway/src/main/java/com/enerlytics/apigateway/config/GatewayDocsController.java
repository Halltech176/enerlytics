package com.enerlytics.apigateway.config;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.node.ObjectNode;

import java.util.Map;

@Hidden
@RestController
public class GatewayDocsController {
    private static final Map<String, Integer> PORTS = Map.of(
            "user", 8080, "device", 8081, "ingestion", 8082, "insight", 8085);
    private final RestClient client;

    public GatewayDocsController() {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(10000);
        client = RestClient.builder().requestFactory(factory).build();
    }

    @GetMapping("/v3/api-docs/{service:user|device|ingestion|insight}")
    public ObjectNode document(@PathVariable String service) {
        ObjectNode spec;
        try {
            spec = client.get().uri("http://localhost:{port}/v3/api-docs", PORTS.get(service))
                    .retrieve().body(ObjectNode.class);
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Cannot load " + service + " API", ex);
        }
        if (spec == null || !spec.has("openapi")) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Missing OpenAPI document");
        }

        // Keep Swagger requests on the authenticated gateway origin.
        spec.putArray("servers").addObject().put("url", "/");
        spec.withObjectProperty("components").withObjectProperty("securitySchemes")
                .putObject("bearerAuth").put("type", "http").put("scheme", "bearer").put("bearerFormat", "JWT");
        spec.putArray("security").addObject().putArray("bearerAuth");
        return spec;
    }
}
