package com.enerlytics.usageservice.service;

import com.enerlytics.usageservice.client.DeviceClient;
import com.enerlytics.usageservice.client.UserClient;
import com.enerlytics.usageservice.dto.DeviceDto;
import com.enerlytics.usageservice.dto.UsageDto;
import com.enerlytics.usageservice.dto.UserDto;
import com.enerlytics.usageservice.kafa.event.AlertingEvent;
import com.enerlytics.usageservice.kafa.event.EnergyUsageEvent;
import com.enerlytics.usageservice.model.Device;
import com.enerlytics.usageservice.model.DeviceEnergy;

import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.client.write.Point;
import com.influxdb.query.FluxRecord;
import com.influxdb.query.FluxTable;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class UsageService {

    private final InfluxDBClient influxDBClient;
    private final DeviceClient deviceClient;
    private final UserClient userClient;

    @Value("${influx.bucket}")
    private String influxBucket;

    @Value("${influx.org}")
    private String influxOrg;

    private final KafkaTemplate<String, AlertingEvent> kafkaTemplate;


    @KafkaListener(
            topics = "energy-usage",
            groupId = "usage-service",
            batch = "true",
            concurrency = "3"
    )
    public void energyUsageEvent(List<EnergyUsageEvent> events) {

        List<Point> points = events.stream().map(event -> Point.measurement("energy_usage")
                .addTag("deviceId", String.valueOf(event.deviceId()))
                .addField("energyConsumed", event.energyConsumed())
                .time(event.timestamp(), WritePrecision.NS))
                .toList();

        influxDBClient.getWriteApiBlocking()
                .writePoints(influxBucket, influxOrg, points);

        log.debug("Stored {} energy readings", points.size());
    }

    @Scheduled(cron = "*/10 * * * * *")
    public void aggregateDeviceEnergyUsage() {

        Instant now = Instant.now();
        Instant oneHourAgo = now.minus(1, ChronoUnit.HOURS);

        String fluxQuery = String.format("""
                from(bucket: "%s")
                  |> range(start: time(v: "%s"), stop: time(v: "%s"))
                  |> filter(fn: (r) => r["_measurement"] == "energy_usage")
                  |> filter(fn: (r) => r["_field"] == "energyConsumed")
                  |> group(columns: ["deviceId"])
                  |> sum(column: "_value")
                """, influxBucket, oneHourAgo, now);

        Map<Long, Double> aggregatedUsage =
                executeAggregationQuery(fluxQuery);

        List<DeviceEnergy> deviceEnergies = new ArrayList<>();

        aggregatedUsage.forEach((deviceId, energyConsumed) ->
                deviceEnergies.add(
                        DeviceEnergy.builder()
                                .deviceId(deviceId)
                                .energyConsumed(energyConsumed)
                                .build()
                )
        );

        log.info(
                "Aggregated device energies over the past hour: {}",
                deviceEnergies
        );

        // Retrieve device ownership information
        for (DeviceEnergy deviceEnergy : deviceEnergies) {

            try {

                DeviceDto deviceResponse =
                        deviceClient.getDeviceById(
                                deviceEnergy.getDeviceId()
                        );

                if (deviceResponse == null ||
                        deviceResponse.id() == null) {

                    log.warn(
                            "Device not found for ID: {}",
                            deviceEnergy.getDeviceId()
                    );

                    continue;
                }

                deviceEnergy.setUserId(deviceResponse.userId());

            } catch (HttpClientErrorException.NotFound e) {
                log.debug("Skipping readings for missing device {}", deviceEnergy.getDeviceId());
            } catch (Exception e) {

                log.warn(
                        "Failed to fetch device for ID: {}",
                        deviceEnergy.getDeviceId(),
                        e
                );
            }
        }

        // Remove devices without an associated user
        deviceEnergies.removeIf(
                deviceEnergy -> deviceEnergy.getUserId() == null
        );

        // Group device energy consumption by user
        Map<Long, List<DeviceEnergy>> userDeviceEnergyMap =
                deviceEnergies.stream()
                        .collect(Collectors.groupingBy(
                                DeviceEnergy::getUserId
                        ));

        log.info(
                "User-Device Energy Map: {}",
                userDeviceEnergyMap
        );

        List<Long> userIds = new ArrayList<>(userDeviceEnergyMap.keySet());
        final  Map<Long, Double> userThresholdMap = new HashMap<>();
        final Map<Long, String> userEmailMap = new HashMap<>();

        for (final Long userId : userIds){
            try {
                UserDto user = userClient.getUserById(userId);
                if (user == null || user.id() == null || !user.alerting()) {
                    log.warn("User not found or alerting disabled for ID: {}", userId);
                    continue;
                }
                userThresholdMap.put(userId, user.energyAlertingThreshold());
                userEmailMap.put(userId, user.email());
            } catch (Exception e) {
                log.warn("Failed to fetch user for ID : {}", userId);
            }
            log.info("User Threshold Map : {}", userThresholdMap);
        }

        final List<Long> alertedUsers = new ArrayList<>(userThresholdMap.keySet());
        for (final Long userId : alertedUsers) {
            final Double threshold = userThresholdMap.get(userId);
            final List<DeviceEnergy> devices = userDeviceEnergyMap.get(userId);

            final Double totalConsumption = devices.stream()
                    .mapToDouble(DeviceEnergy::getEnergyConsumed)
                    .sum();

            if (totalConsumption > threshold) {
                log.info("ALERT: User ID {} has exceeded the energy threshold! " +
                                "Total Consumption: {}, Threshold: {}",
                        userId, totalConsumption, threshold);
                // Put message on kafak alert-topic
                final AlertingEvent alertingEvent = AlertingEvent.builder()
                        .userId(userId)
                        .message("Energy consumption threshold exceeded")
                        .threshold(threshold)
                        .energyConsumed(totalConsumption)
                        .email(userEmailMap.get(userId))
                        .build();
                kafkaTemplate.send("energy-alerts", alertingEvent);
            } else {
                log.info("User ID {} is within the energy threshold. " +
                                "Total Consumption: {}, Threshold: {}",
                        userId, totalConsumption, threshold);
            }
        }


        // Calculate total energy consumption per user
//        Map<Long, Double> userEnergyConsumptionMap =
//                deviceEnergies.stream()
//                        .collect(Collectors.groupingBy(
//                                DeviceEnergy::getUserId,
//                                Collectors.summingDouble(
//                                        DeviceEnergy::getEnergyConsumed
//                                )
//                        ));
//
//        log.info(
//                "Total energy consumption per user: {}",
//                userEnergyConsumptionMap
//        );
    }

    public UsageDto getXDaysUsageForUser(Long userId, int days) {

        if (days <= 0) {
            throw new IllegalArgumentException(
                    "Number of days must be greater than zero"
            );
        }

        // Validate user through the User Service
        validateUser(userId);

        log.info(
                "Getting usage for user ID {} over the past {} days",
                userId,
                days
        );

        // Retrieve all devices belonging to the user
        List<DeviceDto> devicesDto =
                deviceClient.getAllDevicesForUser(userId);

        List<Device> devices = devicesDto.stream()
                .map(deviceDto -> Device.builder()
                        .id(deviceDto.id())
                        .name(deviceDto.name())
                        .type(deviceDto.type())
                        .location(deviceDto.location())
                        .userId(deviceDto.userId())
                        .build()
                )
                .toList();

        if (devices.isEmpty()) {

            return UsageDto.builder()
                    .userId(userId)
                    .devices(List.of())
                    .build();
        }

        // Extract device IDs
        List<String> deviceIdStrings = devices.stream()
                .map(Device::getId)
                .filter(Objects::nonNull)
                .map(String::valueOf)
                .toList();

        if (deviceIdStrings.isEmpty()) {

            return UsageDto.builder()
                    .userId(userId)
                    .devices(List.of())
                    .build();
        }

        Instant now = Instant.now();
        Instant start = now.minus(days, ChronoUnit.DAYS);

        // Construct device filter for the Flux query
        String deviceFilter = deviceIdStrings.stream()
                .map(id -> String.format(
                        "r[\"deviceId\"] == \"%s\"",
                        id
                ))
                .collect(Collectors.joining(" or "));

        String fluxQuery = String.format("""
                from(bucket: "%s")
                  |> range(start: time(v: "%s"), stop: time(v: "%s"))
                  |> filter(fn: (r) => r["_measurement"] == "energy_usage")
                  |> filter(fn: (r) => r["_field"] == "energyConsumed")
                  |> filter(fn: (r) => %s)
                  |> group(columns: ["deviceId"])
                  |> sum(column: "_value")
                """, influxBucket, start, now, deviceFilter);

        Map<Long, Double> aggregatedMap =
                executeAggregationQuery(fluxQuery);

        // Populate aggregated consumption for each device
        for (Device device : devices) {

            if (device.getId() == null) {
                continue;
            }

            device.setEnergyConsumed(
                    aggregatedMap.getOrDefault(
                            device.getId(),
                            0.0
                    )
            );
        }

        log.info(
                "Aggregated energy consumption for user ID {}: {}",
                userId,
                aggregatedMap
        );

        // Convert devices into response DTOs
        List<DeviceDto> resultDevices = devices.stream()
                .map(device -> DeviceDto.builder()
                        .id(device.getId())
                        .name(device.getName())
                        .type(device.getType())
                        .location(device.getLocation())
                        .userId(device.getUserId())
                        .energyConsumed(device.getEnergyConsumed())
                        .build()
                )
                .toList();

        return UsageDto.builder()
                .userId(userId)
                .devices(resultDevices)
                .build();
    }

    // Reusable InfluxDB aggregation query
    private Map<Long, Double> executeAggregationQuery(
            String fluxQuery
    ) {

        Map<Long, Double> aggregatedMap = new HashMap<>();

        try {

            List<FluxTable> tables = influxDBClient
                    .getQueryApi()
                    .query(fluxQuery, influxOrg);

            for (FluxTable table : tables) {

                for (FluxRecord record : table.getRecords()) {

                    Object deviceIdValue =
                            record.getValueByKey("deviceId");

                    Object energyValue =
                            record.getValueByKey("_value");

                    if (deviceIdValue == null ||
                            !(energyValue instanceof Number number)) {
                        continue;
                    }

                    try {

                        Long deviceId =
                                Long.valueOf(deviceIdValue.toString());

                        aggregatedMap.merge(
                                deviceId,
                                number.doubleValue(),
                                Double::sum
                        );

                    } catch (NumberFormatException e) {

                        log.warn(
                                "Failed to parse device ID: {}",
                                deviceIdValue
                        );
                    }
                }
            }

            return aggregatedMap;

        } catch (Exception e) {

            log.error(
                    "Failed to query InfluxDB for energy consumption",
                    e
            );

            throw new IllegalStateException(
                    "Failed to retrieve energy consumption data",
                    e
            );
        }
    }

    // Validate that a user exists
    private UserDto validateUser(Long userId) {

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        try {

            UserDto user = userClient.getUserById(userId);

            if (user == null || user.id() == null) {

                throw new IllegalArgumentException(
                        "User not found with ID: " + userId
                );
            }

            return user;

        } catch (HttpClientErrorException.NotFound e) {

            throw new IllegalArgumentException(
                    "User not found with ID: " + userId,
                    e
            );
        }
    }
}
