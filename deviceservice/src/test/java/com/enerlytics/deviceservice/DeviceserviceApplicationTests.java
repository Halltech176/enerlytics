package com.enerlytics.deviceservice;

import com.enerlytics.deviceservice.entity.Device;
import com.enerlytics.deviceservice.model.DeviceType;
import com.enerlytics.deviceservice.repository.DeviceRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@Slf4j
@SpringBootTest
class DeviceserviceApplicationTests {

	private static final int NUMBER_OF_DEVICES = 200;
	private static final int USERS = 10;

	@Autowired
	private DeviceRepository deviceRepository;

	@Test
	void contextLoads() {
	}

	@Disabled
	@Test
	void createDevices() {

		for (int i = 0; i < NUMBER_OF_DEVICES; i++) {

			var device = Device.builder()
					.name("Device" + i)
					.location("Location" + ((i % 3) + 1))
					.type(DeviceType.values()[
							i % DeviceType.values().length
							])
					.user_id((long) ((i % USERS) + 1))
					.build();

			deviceRepository.save(device);
		}

		log.info(
				"Device Repository has been populated with {} devices",
				NUMBER_OF_DEVICES
		);
	}
}