package com.enerlytics.insightservice.service;

import com.enerlytics.insightservice.client.UsageClient;
import com.enerlytics.insightservice.dto.DeviceDto;
import com.enerlytics.insightservice.dto.InsightDto;
import com.enerlytics.insightservice.dto.UsageDto;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class InsightService {

    private final UsageClient usageClient;

    private final ChatClient mistralChatClient;

    public InsightDto getSavingTips(Long userId) {
        return generateInsight(userId, "Give three actionable energy-saving tips.");
    }

    public InsightDto getOverview(Long userId) {
        return generateInsight(userId, "Summarize how energy use is distributed across devices.");
    }

    private InsightDto generateInsight(Long userId, String task) {
        final UsageDto usageData = usageClient.getXDaysUsageForUser(userId, 3);
        if (usageData.devices().isEmpty()) {
            return new InsightDto(userId, "No devices found for this user.", 0);
        }
        double totalUsage = usageData.devices().stream()
                .mapToDouble(DeviceDto::energyConsumed).sum();

        var readings = usageData.devices().stream().map(DeviceDto::energyConsumed).toList();
        String tips = mistralChatClient.prompt()
                .user(task + " Over the last three days, total consumption was " + totalUsage
                        + ". Consumption per device was " + readings)
                .call()
                .content();
        return new InsightDto(userId, tips, totalUsage);
    }

}
