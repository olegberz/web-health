package com.berzins.healthmonitor.controller;

import com.berzins.healthmonitor.domain.CheckResult;
import com.berzins.healthmonitor.service.MonitoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class MonitorController {

    private final MonitoringService monitoringService;

    @GetMapping("/")
    public String dashboard(Model model) {
        Map<String, CheckResult> resultMap = monitoringService.getLatestResultPerUrl()
                .stream()
                .collect(Collectors.toMap(CheckResult::getUrl, r -> r));

        model.addAttribute("resultMap",     resultMap);
        model.addAttribute("recentResults", monitoringService.getRecentResults());
        model.addAttribute("monitoredUrls", monitoringService.getMonitoredUrls());
        model.addAttribute("totalChecks",   monitoringService.getTotalChecks());
        model.addAttribute("totalOffline",  monitoringService.getTotalOfflineCount());
        return "dashboard";
    }

    @PostMapping("/api/check-now")
    @ResponseBody
    public ResponseEntity<Map<String, String>> triggerManualCheck() {
        monitoringService.runCheckCycle();
        return ResponseEntity.ok(Map.of("message", "done"));
    }

    @PostMapping("/api/urls/add")
    @ResponseBody
    public ResponseEntity<Map<String, String>> addUrl(@RequestParam String url) {
        monitoringService.addUrl(url);
        return ResponseEntity.ok(Map.of("message", "added"));
    }

    @DeleteMapping("/api/urls/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, String>> removeUrl(@PathVariable Long id) {
        monitoringService.removeUrl(id);
        return ResponseEntity.ok(Map.of("message", "removed"));
    }

    @GetMapping("/api/results")
    @ResponseBody
    public ResponseEntity<List<CheckResult>> apiResults() {
        return ResponseEntity.ok(monitoringService.getRecentResults());
    }
}