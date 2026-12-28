package com.enerlytics.deviceservice.service;


import com.enerlytics.deviceservice.dto.DeviceDto;
import java.util.List;
import com.enerlytics.deviceservice.entity.Device;
import com.enerlytics.deviceservice.exception.DeviceNotFoundException;
import com.enerlytics.deviceservice.repository.DeviceRepository;
import org.springframework.stereotype.Service;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;

    public DeviceService(DeviceRepository deviceRepository){
        this.deviceRepository = deviceRepository;
    }

    public List<Long> getAssignedDeviceIds() {
        return deviceRepository.findAssignedDeviceIds();
    }

    public DeviceDto getDeviceById(Long id){
        Device device = deviceRepository.findById(id).orElseThrow(() -> new DeviceNotFoundException("No Device Found"));

        return mapToDto(device);
    }

    public DeviceDto createDevice(DeviceDto deviceDto){

        final Device createdDevice = Device.builder()
                .name(deviceDto.getName())
                .location(deviceDto.getLocation())
                .type(deviceDto.getType())
                .user_id(deviceDto.getUserId())
                .build();

        Device device = deviceRepository.save(createdDevice);

            return mapToDto(device);
    }

    public DeviceDto updateDevice(Long id, DeviceDto input){
        Device existing = deviceRepository.findById(id).orElseThrow(() -> new DeviceNotFoundException("Device not found with ID : " + id));

        existing.setName(input.getName());
        existing.setLocation(input.getLocation());
        existing.setType(input.getType());
        existing.setUser_id(input.getUserId());

        final Device updatedDevice = deviceRepository.save(existing);

        return mapToDto(updatedDevice);

    }

    public void deleteDevice(Long id){
        if(!deviceRepository.existsById(id)){
            throw new DeviceNotFoundException("Device with ID not found : " + id);
        }
        deviceRepository.deleteById(id);
    }

    public List<DeviceDto> getAllDevicesByUserId(Long userId){
        List<Device> devices = deviceRepository.findAllByUserId(userId);
        return devices.stream().map(this::mapToDto).toList();

    }


    private DeviceDto mapToDto(Device device) {
        return DeviceDto.builder()
                .id(device.getId())
                .name(device.getName())
                .type(device.getType())
                .location(device.getLocation())
                .userId(device.getUser_id())
                .build();
    }


}
