package com.enerlytics.deviceservice.repository;

import com.enerlytics.deviceservice.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

@Repository
public interface DeviceRepository extends JpaRepository<Device, Long> {
    List<Device> id(Long id);

    @Query("select d.id from Device d where d.user_id is not null")
    List<Long> findAssignedDeviceIds();

    List<Device> findAllByUserId(Long userId);
}
