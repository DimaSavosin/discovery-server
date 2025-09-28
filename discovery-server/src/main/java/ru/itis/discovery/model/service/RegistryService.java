package ru.itis.discovery.model.service;

import org.springframework.stereotype.Service;

import ru.itis.discovery.model.dto.ServiceInstance;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class RegistryService {

    private final Map<String, CopyOnWriteArrayList<ServiceInstance>> registry = new ConcurrentHashMap<>();

    private final Map<String, AtomicInteger> rrIndex = new ConcurrentHashMap<>();

    public void register(String serviceName, String host, int port) {
        var list = registry.computeIfAbsent(serviceName, k -> new CopyOnWriteArrayList<>());

        if (list.stream().noneMatch(i -> i.getHost().equals(host) && i.getPort() == port)) {
            list.add(new ServiceInstance(host, port));
        }
        rrIndex.computeIfAbsent(serviceName, k -> new AtomicInteger(0));
    }

    public Optional<ServiceInstance> next(String serviceName) {
        var list = registry.get(serviceName);
        if (list == null || list.isEmpty()) return Optional.empty();
        var idx = rrIndex.get(serviceName).getAndUpdate(i -> (i + 1) % list.size());
        return Optional.of(list.get(idx));
    }

    public Map<String, CopyOnWriteArrayList<ServiceInstance>> snapshot() {
        return registry;
    }

    public void remove(String serviceName, ServiceInstance inst) {
        var list = registry.get(serviceName);
        if (list != null) {
            list.removeIf(i -> i.getHost().equals(inst.getHost()) && i.getPort() == inst.getPort());
        }
    }
}

