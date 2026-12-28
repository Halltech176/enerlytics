package com.enerlytics.usageservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record DeviceDto(
        @Schema(description = "Server-assigned identifier", example = "42", accessMode = Schema.AccessMode.READ_ONLY)
        Long id,
        @Schema(description = "Display name", example = "Kitchen light")
        String name,
        @Schema(description = "Device category", example = "LIGHT")
        String type,
        @Schema(description = "Installation area", example = "Kitchen")
        String location,
        @Schema(description = "User identifier", example = "1")
        Long userId,
        @Schema(description = "Energy consumed", example = "0.75")
        Double energyConsumed
) {
}