package ru.itis.starter;

import lombok.RequiredArgsConstructor;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.URI;
import java.util.Map;

@RequiredArgsConstructor
public class DiscoveryClient {
    private final static String HTTP = "http://";

    private final WebClient webClient;
    private final DiscoveryProperties props;

    public URI getInstance(String serviceName) {
        Map<String, Object> response = webClient.get()
                .uri(props.getServerUrl() + "/discover/" + serviceName)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        String host = (String) response.get("host");
        Integer port = (Integer) response.get("port");
        return URI.create(HTTP + host + ":" + port);
    }
}
