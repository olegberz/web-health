package com.berzins.healthmonitor.scheduler;

import com.berzins.healthmonitor.service.MonitoringService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MonitorScheduler {

    private final MonitoringService monitoringService;

    @Value("${monitor.interval-seconds:10}")
    private int intervalSeconds;

    @Scheduled(
            initialDelayString  = "#{5000}",
            fixedDelayString    = "#{${monitor.interval-seconds:10} * 1000}"
    )
    public void scheduledCheckCycle() {
        log.debug("Scheduler triggered (interval={}s)", intervalSeconds);
        monitoringService.runCheckCycle();
    }
}
