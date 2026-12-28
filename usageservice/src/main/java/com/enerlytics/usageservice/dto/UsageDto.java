package com.enerlytics.usageservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;

@Builder
public record UsageDto(
        @Schema(description = "User identifier", example = "1")
        Long userId,
        @Schema(description = "Devices assigned to this user")
        List<DeviceDto> devices
) {
}