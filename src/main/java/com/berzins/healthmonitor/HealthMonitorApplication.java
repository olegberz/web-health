package com.berzins.healthmonitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Application entry point.
 *
 * @EnableScheduling activates Spring's task scheduling infrastructure,
 * which drives the Scheduler Layer (@Scheduled in MonitorScheduler).
 */
@SpringBootApplication
@EnableScheduling
public class HealthMonitorApplication {

    public static void main(String[] args) {
        SpringApplication.run(HealthMonitorApplication.class, args);
    }
}
