package com.berzins.healthmonitor.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "monitored_urls")
public class MonitoredUrl {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 2048)
    private String url;

    public MonitoredUrl() {}

    public MonitoredUrl(String url) {
        this.url = url;
    }

    public Long getId() { return id; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
}