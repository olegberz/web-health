package com.berzins.healthmonitor.repository;

import com.berzins.healthmonitor.domain.CheckResult;
import com.berzins.healthmonitor.domain.CheckStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CheckResultRepository extends JpaRepository<CheckResult, Long> {

    Optional<CheckResult> findTopByUrlOrderByCheckedAtDesc(String url);

    List<CheckResult> findByUrlOrderByCheckedAtDesc(String url);

    List<CheckResult> findTop50ByOrderByCheckedAtDesc();

    long countByStatus(CheckStatus status);

    @Query("""
            SELECT cr FROM CheckResult cr
            WHERE cr.checkedAt = (
                SELECT MAX(cr2.checkedAt) FROM CheckResult cr2 WHERE cr2.url = cr.url
            )
            ORDER BY cr.url
            """)
    List<CheckResult> findLatestResultPerUrl();
}
