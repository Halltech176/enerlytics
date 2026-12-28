package com.enerlytics.usageservice.controller;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.enerlytics.usageservice.dto.UsageDto;
import com.enerlytics.usageservice.service.UsageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@OpenAPIDefinition(info = @Info(title = "Enerlytics Usage API", version = "v1",
        description = "Aggregate energy readings from InfluxDB over a rolling window ending now."))
@Tag(name = "Usage")
@RestController
@RequestMapping("/api/v1/usage")
public class UsageController {

    private final UsageService usageService;

    public UsageController(UsageService usageService){
        this.usageService = usageService;
    }


    @Operation(summary = "Get consumption by device")
    @ApiResponse(responseCode = "200", description = "Assigned devices with totals for the requested period. Missing readings count as zero.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Malformed request or invalid parameter format", content = @Content)
    @GetMapping("/{userId}")
    public ResponseEntity<UsageDto> getUserDeviceUsage(
            @Parameter(description = "User ID", example = "1") @PathVariable Long userId,
            @Parameter(description = "Rolling window in days", schema = @io.swagger.v3.oas.annotations.media.Schema(minimum = "1"))
            @RequestParam(defaultValue = "3") int days
    ){
        final UsageDto usage = usageService.getXDaysUsageForUser(userId, days);
        return ResponseEntity.ok(usage);
    }

}
