package com.enerlytics.insightservice.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record InsightDto(
        @Schema(description = "User identifier", example = "1")
        Long userId,
        @Schema(description = "Generated insight or no-device message", example = "Lighting accounts for most consumption.")
        String tips,
        @Schema(description = "Total across devices over three days", example = "12.5")
        double energyUsage
) {
}
