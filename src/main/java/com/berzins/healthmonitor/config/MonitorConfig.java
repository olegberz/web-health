package com.berzins.healthmonitor.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class MonitorConfig {

    @Value("${monitor.interval-seconds:10}")
    private int intervalSeconds;

    @Value("${monitor.timeout-seconds:5}")
    private int timeoutSeconds;

    @Bean
    public HttpClient httpClient() {
        return HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(timeoutSeconds))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public int getIntervalSeconds() { return intervalSeconds; }
    public int getTimeoutSeconds() { return timeoutSeconds; }
}