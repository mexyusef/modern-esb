package com.esb.connector.repository;

import com.esb.connector.model.Connector;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class ConnectorRepository {

    private final Map<Long, Connector> connectors = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public List<Connector> findAll() {
        return new ArrayList<>(connectors.values());
    }

    public List<Connector> findAllActive() {
        return connectors.values().stream()
                .filter(connector -> Boolean.TRUE.equals(connector.getActive()))
                .collect(Collectors.toList());
    }

    public Optional<Connector> findById(Long id) {
        return Optional.ofNullable(connectors.get(id));
    }

    public Optional<Connector> findByNameAndActive(String name, boolean active) {
        return connectors.values().stream()
                .filter(connector -> name.equals(connector.getName()) && active == connector.getActive())
                .findFirst();
    }

    public Optional<Connector> findByName(String name) {
        return connectors.values().stream()
                .filter(connector -> name.equals(connector.getName()))
                .findFirst();
    }

    public List<Connector> findByTypeAndActive(String type, boolean active) {
        return connectors.values().stream()
                .filter(connector -> type.equals(connector.getType()) && active == connector.getActive())
                .collect(Collectors.toList());
    }

    public boolean existsByName(String name) {
        return connectors.values().stream()
                .anyMatch(connector -> name.equals(connector.getName()));
    }

    public List<Connector> findByStatus(String status) {
        return connectors.values().stream()
                .filter(connector -> status.equals(connector.getStatus()))
                .collect(Collectors.toList());
    }

    public Optional<Connector> findByHealthCheckUrlNotNullAndActive(boolean active) {
        return connectors.values().stream()
                .filter(connector -> connector.getHealthCheckUrl() != null && active == connector.getActive())
                .findFirst();
    }

    public Connector save(Connector connector) {
        if (connector.getId() == null) {
            connector.setId(idGenerator.getAndIncrement());
        }
        connectors.put(connector.getId(), connector);
        return connector;
    }

    public void deleteById(Long id) {
        connectors.remove(id);
    }

    public long count() {
        return connectors.size();
    }
}