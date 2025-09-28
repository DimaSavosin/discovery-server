package ru.itis.discovery.model.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.itis.discovery.model.dto.RegistrationRequest;
import ru.itis.discovery.model.service.RegistryService;


import java.util.Map;
@RequiredArgsConstructor
@RestController
public class DiscoveryController {
    private final static String HOST = "localhost";
    private final RegistryService registry;

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@RequestBody RegistrationRequest req, HttpServletRequest http) {
        registry.register(req.getServiceName(), HOST, req.getPort());
        return ResponseEntity.ok(Map.of("status", "registered"));
    }


    @GetMapping("/discover/{serviceName}")
    public ResponseEntity<?> discover(@PathVariable String serviceName) {
        return registry.next(serviceName)
                .<ResponseEntity<?>>map(i -> ResponseEntity.ok(Map.of(
                        "host", i.getHost(),
                        "port", i.getPort()
                )))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}

