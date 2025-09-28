package ru.itis.starter;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Configuration
@EnableConfigurationProperties(DiscoveryProperties.class)
@RequiredArgsConstructor
public class DiscoveryAutoConfiguration {

    private final DiscoveryProperties props;
    private final WebClient.Builder webClientBuilder = WebClient.builder();

    @PostConstruct
    public void register() {
        WebClient webClient = webClientBuilder.build();
        webClient.post()
                .uri(props.getServerUrl() + "/register")
                .bodyValue(Map.of(
                        "serviceName", props.getServiceName(),
                        "port", props.getServicePort()
                ))
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }

    @Bean
    @ConditionalOnMissingBean
    public DiscoveryClient discoveryClient() {
        return new DiscoveryClient(webClientBuilder.build(), props);
    }
}
