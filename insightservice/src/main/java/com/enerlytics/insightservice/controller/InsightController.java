package com.enerlytics.insightservice.controller;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.enerlytics.insightservice.dto.InsightDto;
import com.enerlytics.insightservice.service.InsightService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@OpenAPIDefinition(info = @Info(title = "Enerlytics Insight API", version = "v1",
        description = "Analyze the last three days of usage with Mistral. Users without devices receive a message and a zero total."))
@Tag(name = "Insight")
@RestController
@RequestMapping("/api/v1/insight")
public class InsightController {

    private final InsightService insightService;

    public InsightController(
            InsightService insightService
    ){
        this.insightService = insightService;
    }

    @Operation(summary = "Request three energy-saving tips")
    @ApiResponse(responseCode = "200", description = "Recommendations and total consumption", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Malformed request or invalid parameter format", content = @Content)
    @GetMapping("/saving-tips/{userId}")
    public ResponseEntity<InsightDto> getSavingTips(@Parameter(description = "User ID", example = "1") @PathVariable Long userId){
        final InsightDto insight = insightService.getSavingTips(userId);
        return ResponseEntity.ok(insight);
    }

    @Operation(summary = "Summarize consumption across devices")
    @ApiResponse(responseCode = "200", description = "Usage overview and total consumption", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Malformed request or invalid parameter format", content = @Content)
    @GetMapping("/overview/{userId}")
    public ResponseEntity<InsightDto> getOverview(@Parameter(description = "User ID", example = "1") @PathVariable Long userId){
        final InsightDto insight = insightService.getOverview(userId);
        return ResponseEntity.ok(insight);
    }


}
