package com.enerlytics.ingestionservice.controller;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.enerlytics.ingestionservice.dto.EnergyUsageDto;
import com.enerlytics.ingestionservice.service.IngestionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@OpenAPIDefinition(info = @Info(title = "Enerlytics Ingestion API", version = "v1",
        description = "Publish timestamped readings to the energy-usage Kafka topic for asynchronous processing."))
@Tag(name = "Ingestion")
@RestController
@RequestMapping("/api/v1/ingestion")
public class IngestionController {

    private final IngestionService ingestionService;

    public IngestionController(IngestionService ingestionService){

        this.ingestionService = ingestionService;
    }

    @Operation(summary = "Submit a device reading")
    @ApiResponse(responseCode = "201", description = "Publication requested. Storage and alert processing happen asynchronously.", content = @Content)
    @ApiResponse(responseCode = "400", description = "Malformed request or invalid parameter format", content = @Content)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void ingestData(@RequestBody EnergyUsageDto energyUsageDto){
        ingestionService.ingestEnergyUsage(energyUsageDto);
    }

}
