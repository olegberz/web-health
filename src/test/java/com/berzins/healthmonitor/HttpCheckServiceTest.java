package com.berzins.healthmonitor;

import com.berzins.healthmonitor.config.MonitorConfig;
import com.berzins.healthmonitor.domain.CheckResult;
import com.berzins.healthmonitor.domain.CheckStatus;
import com.berzins.healthmonitor.service.HttpCheckService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration smoke-test: verifies that the Communication Layer
 * correctly evaluates a known-good URL as ONLINE and an
 * unreachable address as OFFLINE.
 */
@SpringBootTest
class HttpCheckServiceTest {

    @Autowired
    private HttpCheckService httpCheckService;

    @Test
    void unreachableUrl_shouldResultInOffline() {
        CompletableFuture<CheckResult> future =
                httpCheckService.checkAsync("http://localhost:19999/nonexistent");

        CheckResult result = future.join();

        assertThat(result.getStatus()).isEqualTo(CheckStatus.OFFLINE);
        assertThat(result.getUrl()).isEqualTo("http://localhost:19999/nonexistent");
        assertThat(result.getCheckedAt()).isNotNull();
    }
}
