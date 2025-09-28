package ru.itis.discovery.model.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
@Getter
@Setter
@ConfigurationProperties(prefix = "discovery")
public class HealthProps {
    private String healthPath = "/actuator/health";
    private int timeoutMs = 1500;
    private long intervalMs = 10_000;
}
