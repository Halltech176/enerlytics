package com.enerlytics.ingestionservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;

import java.time.Instant;


@Builder
public record EnergyUsageDto (

    @Schema(description = "Reporting device", example = "42")
    Long deviceId,

    @Schema(description = "Energy consumed", example = "0.75")
    double energyConsumed,

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "Reading time in ISO 8601 UTC", example = "2026-12-28T09:30:00Z")
    Instant timestamp

) {}
