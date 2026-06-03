package com.berzins.healthmonitor.domain;

/**
 * Represents the evaluated health status of a monitored URL.
 * Maps directly to the Evaluation step in the algorithm:
 * HTTP 200 → ONLINE, anything else (or network error) → OFFLINE.
 */
public enum CheckStatus {
    ONLINE,
    OFFLINE
}
