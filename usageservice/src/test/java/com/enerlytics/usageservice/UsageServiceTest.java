package com.enerlytics.usageservice;

import com.enerlytics.usageservice.client.*;
import com.enerlytics.usageservice.dto.*;
import com.enerlytics.usageservice.kafa.event.*;
import com.enerlytics.usageservice.service.UsageService;
import com.influxdb.client.*;
import com.influxdb.query.*;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.*;

class UsageServiceTest {
    private final InfluxDBClient influx = mock(InfluxDBClient.class);
    private final DeviceClient devices = mock(DeviceClient.class);
    private final UserClient users = mock(UserClient.class);
    private final KafkaTemplate<String, AlertingEvent> kafka = mock(KafkaTemplate.class);
    private final UsageService service = new UsageService(influx, devices, users, kafka);

    @Test
    void writesOneBatchPerPoll() {
        var writer = mock(WriteApiBlocking.class);
        when(influx.getWriteApiBlocking()).thenReturn(writer);
        service.energyUsageEvent(List.of(new EnergyUsageEvent(1L, 2, Instant.now()),
                new EnergyUsageEvent(2L, 3, Instant.now())));
        verify(writer).writePoints(isNull(), isNull(), argThat(points -> points.size() == 2));
    }

    @Test
    void onlyAlertsEnabledUsersAboveThreshold() {
        var query = mock(QueryApi.class);
        var table = mock(FluxTable.class);
        var record = mock(FluxRecord.class);
        when(influx.getQueryApi()).thenReturn(query);
        when(query.query(anyString(), (String) isNull())).thenReturn(List.of(table));
        var missing = mock(FluxRecord.class);
        when(missing.getValueByKey("deviceId")).thenReturn("5");
        when(missing.getValueByKey("_value")).thenReturn(100.0);
        when(devices.getDeviceById(5L)).thenThrow(org.springframework.web.client.HttpClientErrorException.NotFound.class);
        when(table.getRecords()).thenReturn(List.of(missing, record));
        when(record.getValueByKey("deviceId")).thenReturn("1");
        when(record.getValueByKey("_value")).thenReturn(5.0);
        when(devices.getDeviceById(1L)).thenReturn(DeviceDto.builder().id(1L).userId(2L).build());
        when(users.getUserById(2L)).thenReturn(
                UserDto.builder().id(2L).alerting(false).energyAlertingThreshold(4).build(),
                UserDto.builder().id(2L).alerting(true).energyAlertingThreshold(5).build(),
                UserDto.builder().id(2L).alerting(true).energyAlertingThreshold(4).build());
        service.aggregateDeviceEnergyUsage();
        service.aggregateDeviceEnergyUsage();
        verifyNoInteractions(kafka);
        service.aggregateDeviceEnergyUsage();
        verify(kafka).send(eq("energy-alerts"), argThat(event ->
                event.userId() == 2L && event.energyConsumed() == 5 && event.threshold() == 4));
    }
}
