package com.berzins.healthmonitor.service;

import com.berzins.healthmonitor.config.MonitorConfig;
import com.berzins.healthmonitor.domain.CheckResult;
import com.berzins.healthmonitor.domain.CheckStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class HttpCheckService {

    private final HttpClient httpClient;
    private final MonitorConfig monitorConfig;

    public CompletableFuture<CheckResult> checkAsync(String url) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .timeout(Duration.ofSeconds(monitorConfig.getTimeoutSeconds()))
                .header("User-Agent", "HealthMonitor/1.0 (Turiba-CourseWork)")
                .build();

        long startTime = System.currentTimeMillis();

        return httpClient
                .sendAsync(request, HttpResponse.BodyHandlers.discarding())
                .thenApply(response -> evaluate(url, response.statusCode(), startTime, null))
                .exceptionally(ex -> evaluate(url, -1, startTime, ex.getMessage()));
    }

    private CheckResult evaluate(String url, int statusCode, long startTime, String errorMsg) {
        long responseTime = System.currentTimeMillis() - startTime;
        CheckStatus status = (statusCode == 200) ? CheckStatus.ONLINE : CheckStatus.OFFLINE;

        CheckResult result = CheckResult.builder()
                .url(url)
                .httpStatusCode(statusCode)
                .responseTimeMs(responseTime)
                .status(status)
                .errorMessage(errorMsg)
                .checkedAt(LocalDateTime.now())
                .build();

        log.info("[CHECK] {} | status={} | httpCode={} | responseTime={}ms",
                url, status, statusCode, responseTime);

        return result;
    }
}
