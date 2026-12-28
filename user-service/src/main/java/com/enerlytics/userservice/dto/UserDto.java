package com.enerlytics.userservice.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {

    @Schema(description = "Server-assigned identifier", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;
    @Schema(description = "Display name", example = "Ada")
    private String name;
    @Schema(description = "Family name", example = "Okafor")
    private String surname;
    @Schema(description = "Alert recipient", example = "ada@example.org")
    private String email;
    @Schema(description = "User address", example = "10 Lake Road")
    private String address;
    @Schema(description = "Enable threshold notifications", example = "true")
    private boolean alerting;
    @Schema(description = "Consumption threshold for alerts", example = "15")
    private double energyAlertingThreshold;

}
