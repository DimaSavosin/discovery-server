package ru.itis.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import ru.itis.starter.DiscoveryClient;


import java.net.URI;

@RestController
@RequiredArgsConstructor
public class OrderController {

    private final DiscoveryClient discoveryClient;
    private final WebClient webClient = WebClient.create();

    @GetMapping("/orders/test-user")
    public String callUser() {
        URI userUri = discoveryClient.getInstance("user-service");


        return webClient.get()
                .uri(userUri + "/test")
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
}
