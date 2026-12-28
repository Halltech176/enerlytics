package com.enerlytics.deviceservice.controller;


import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.enerlytics.deviceservice.dto.DeviceDto;
import java.util.List;
import com.enerlytics.deviceservice.entity.Device;
import com.enerlytics.deviceservice.service.DeviceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@OpenAPIDefinition(info = @Info(title = "Enerlytics Device API", version = "v1",
        description = "Register devices and manage their assignment to users."))
@Tag(name = "Device")
@RestController
@RequestMapping("/api/v1/device")
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService){
        this.deviceService = deviceService;
    }

    @Operation(summary = "List assigned device IDs")
    @ApiResponse(responseCode = "200", description = "IDs of devices with an owner", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Malformed request or invalid parameter format", content = @Content)
    @GetMapping("/ids")
    public List<Long> getAssignedDeviceIds() {
        return deviceService.getAssignedDeviceIds();
    }

    @Operation(summary = "Get a device")
    @ApiResponse(responseCode = "200", description = "Device details and owner", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Malformed request or invalid parameter format", content = @Content)
    @ApiResponse(responseCode = "404", description = "Device not found", content = @Content(mediaType = "application/problem+json", schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = org.springframework.http.ProblemDetail.class)))
    @GetMapping("/{id}")
    public ResponseEntity<DeviceDto> getDeviceById(@Parameter(description = "Device ID", example = "42") @PathVariable Long id) {
        DeviceDto device = deviceService.getDeviceById(id);
        return ResponseEntity.ok(device);
    }

    @Operation(summary = "Register a device")
    @ApiResponse(responseCode = "201", description = "Created device with its assigned ID", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Malformed request or invalid parameter format", content = @Content)
    @PostMapping("/create")
    public ResponseEntity<DeviceDto> createDevice(@RequestBody DeviceDto deviceDto){
        DeviceDto device = deviceService.createDevice(deviceDto);
        return new ResponseEntity<>(device, HttpStatus.CREATED);
    }

    @Operation(summary = "Replace device details and ownership")
    @ApiResponse(responseCode = "200", description = "Updated device", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Malformed request or invalid parameter format", content = @Content)
    @ApiResponse(responseCode = "404", description = "Device not found", content = @Content(mediaType = "application/problem+json", schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = org.springframework.http.ProblemDetail.class)))
    @PutMapping("/{id}")
    public ResponseEntity<DeviceDto> updateDevice(@Parameter(description = "Device ID", example = "42") @PathVariable Long id, @RequestBody DeviceDto deviceDto){
        DeviceDto updatedDevice = deviceService.updateDevice(id, deviceDto);
        return ResponseEntity.ok(updatedDevice);
    }

    @Operation(summary = "Delete a device")
    @ApiResponse(responseCode = "204", description = "Device deleted", content = @Content)
    @ApiResponse(responseCode = "400", description = "Malformed request or invalid parameter format", content = @Content)
    @ApiResponse(responseCode = "404", description = "Device not found", content = @Content(mediaType = "application/problem+json", schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = org.springframework.http.ProblemDetail.class)))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDevice(@Parameter(description = "Device ID", example = "42") @PathVariable Long id){
        deviceService.deleteDevice(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "List devices assigned to a user")
    @ApiResponse(responseCode = "200", description = "Device list, empty if none are assigned", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Malformed request or invalid parameter format", content = @Content)
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<DeviceDto>> getAllDevicesByUserId(
            @Parameter(description = "User ID", example = "1") @PathVariable Long userId
    ){
        List<DeviceDto> devices = deviceService.getAllDevicesByUserId(userId);
        return ResponseEntity.ok(devices);
    }
}
