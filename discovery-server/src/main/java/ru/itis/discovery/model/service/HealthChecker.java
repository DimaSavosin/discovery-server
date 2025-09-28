package ru.itis.discovery.model.service;

import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import ru.itis.discovery.model.dto.ServiceInstance;

import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import org.slf4j.Logger;
import ru.itis.discovery.model.config.HealthProps;

@Component

public class HealthChecker {
    private static final Logger log = LoggerFactory.getLogger(HealthChecker.class);

    private final RegistryService registry;
    private final WebClient webClient;
    private final HealthProps props;

    public HealthChecker(RegistryService registry, WebClient.Builder builder, HealthProps props) {
        this.registry = registry;
        this.webClient = builder.build();
        this.props = props;
    }

    @Scheduled(fixedDelayString = "${discovery.interval-ms:10000}")
    public void probeAll() {
        registry.snapshot().forEach((serviceName, list) -> {
            list.forEach(inst -> probeOne(serviceName, inst));
        });
    }

    private void probeOne(String serviceName, ServiceInstance inst) {
        String hp = props.getHealthPath();
        if (hp == null || hp.isBlank()) hp = "/actuator/health";
        if (!hp.startsWith("/")) hp = "/" + hp;

        final String healthPath = hp;


        webClient.get()
                .uri(b -> b.scheme("http")
                        .host(inst.getHost())
                        .port(inst.getPort())
                        .path(healthPath)
                        .build())
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofMillis(props.getTimeoutMs()))
                .onErrorResume(e -> {
                    log.warn("Health check error for {} {}:{} -> {}",
                            serviceName, inst.getHost(), inst.getPort(), e.toString());
                    return Mono.empty();
                })
                .switchIfEmpty(Mono.fromRunnable(() -> {
                    registry.remove(serviceName, inst);
                }))
                .subscribe();
    }

}
