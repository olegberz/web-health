package com.berzins.healthmonitor.service;

import com.berzins.healthmonitor.domain.CheckResult;
import com.berzins.healthmonitor.domain.CheckStatus;
import com.berzins.healthmonitor.domain.MonitoredUrl;
import com.berzins.healthmonitor.repository.CheckResultRepository;
import com.berzins.healthmonitor.repository.MonitoredUrlRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class MonitoringService {

    private final HttpCheckService httpCheckService;
    private final CheckResultRepository checkResultRepository;
    private final MonitoredUrlRepository monitoredUrlRepository;

    public void addUrl(String url) {
        String trimmed = url.trim();
        if (!trimmed.isBlank() && !monitoredUrlRepository.existsByUrl(trimmed)) {
            monitoredUrlRepository.save(new MonitoredUrl(trimmed));
        }
    }

    public void removeUrl(Long id) {
        monitoredUrlRepository.deleteById(id);
    }

    public void runCheckCycle() {
        List<String> urls = monitoredUrlRepository.findAll()
                .stream()
                .map(MonitoredUrl::getUrl)
                .distinct()
                .toList();

        if (urls.isEmpty()) return;

        log.info("--- Check cycle: {} URLs ---", urls.size());

        List<CompletableFuture<CheckResult>> futures = urls.stream()
                .map(httpCheckService::checkAsync)
                .toList();

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        futures.stream().map(CompletableFuture::join).forEach(result -> {
            checkResultRepository.save(result);
            if (result.getStatus() == CheckStatus.OFFLINE) {
                log.warn("[ALERT] {} is OFFLINE", result.getUrl());
            }
        });
    }

    public List<MonitoredUrl> getMonitoredUrls() {
        return monitoredUrlRepository.findAll();
    }

    public List<CheckResult> getLatestResultPerUrl() {
        return checkResultRepository.findLatestResultPerUrl();
    }

    public List<CheckResult> getRecentResults() {
        return checkResultRepository.findTop50ByOrderByCheckedAtDesc();
    }

    public long getTotalChecks() { return checkResultRepository.count(); }
    public long getTotalOfflineCount() { return checkResultRepository.countByStatus(CheckStatus.OFFLINE); }
}