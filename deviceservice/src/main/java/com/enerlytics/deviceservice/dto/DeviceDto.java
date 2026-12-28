package com.enerlytics.deviceservice.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import com.enerlytics.deviceservice.model.DeviceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class DeviceDto {

    @Schema(description = "Display name", example = "Kitchen light")
    private String name;
    @Schema(description = "Device category", example = "LIGHT")
    private DeviceType type;
    @Schema(description = "Installation area", example = "Kitchen")
    private String location;
    @Schema(description = "User identifier", example = "1")
    private Long userId;
    @Schema(description = "Server-assigned identifier", example = "42", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

}
