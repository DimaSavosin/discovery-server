package ru.itis.starter;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "discovery")
public class DiscoveryProperties {
    private String serverUrl;
    private String serviceName;
    private int servicePort;
}
