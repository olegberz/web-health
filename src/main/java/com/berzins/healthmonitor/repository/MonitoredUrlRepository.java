package com.berzins.healthmonitor.repository;

import com.berzins.healthmonitor.domain.MonitoredUrl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MonitoredUrlRepository extends JpaRepository<MonitoredUrl, Long> {
    Optional<MonitoredUrl> findByUrl(String url);
    boolean existsByUrl(String url);
}