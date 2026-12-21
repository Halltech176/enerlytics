package com.enerlytics.ingestionservice.controller;

import com.enerlytics.ingestionservice.dto.EnergyUsageDto;
import com.enerlytics.ingestionservice.service.IngestionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ingestion")
public class IngestionController {

    private final IngestionService ingestionService;

    public IngestionController(IngestionService ingestionService){

        this.ingestionService = ingestionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void ingestData(@RequestBody EnergyUsageDto energyUsageDto){
        ingestionService.ingestEnergyUsage(energyUsageDto);
    }

}
