package com.enerlytics.deviceservice.dto;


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

    private String name;
    private DeviceType type;
    private String location;
    private Long userId;
    private Long id;

}
