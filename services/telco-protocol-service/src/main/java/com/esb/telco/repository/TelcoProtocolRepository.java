package com.esb.telco.repository;

import com.esb.telco.model.TelcoProtocol;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class TelcoProtocolRepository {

    private final Map<Long, TelcoProtocol> protocols = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public List<TelcoProtocol> findAll() {
        return new ArrayList<>(protocols.values());
    }

    public List<TelcoProtocol> findAllActive() {
        return protocols.values().stream()
                .filter(protocol -> Boolean.TRUE.equals(protocol.getActive()))
                .collect(Collectors.toList());
    }

    public Optional<TelcoProtocol> findById(Long id) {
        return Optional.ofNullable(protocols.get(id));
    }

    public Optional<TelcoProtocol> findByProtocolNameAndActive(String protocolName, boolean active) {
        return protocols.values().stream()
                .filter(protocol -> protocolName.equals(protocol.getProtocolName()) && active == protocol.getActive())
                .findFirst();
    }

    public Optional<TelcoProtocol> findByProtocolName(String protocolName) {
        return protocols.values().stream()
                .filter(protocol -> protocolName.equals(protocol.getProtocolName()))
                .findFirst();
    }

    public List<TelcoProtocol> findByVersionAndActive(String version, boolean active) {
        return protocols.values().stream()
                .filter(protocol -> version.equals(protocol.getVersion()) && active == protocol.getActive())
                .collect(Collectors.toList());
    }

    public boolean existsByProtocolName(String protocolName) {
        return protocols.values().stream()
                .anyMatch(protocol -> protocolName.equals(protocol.getProtocolName()));
    }

    public List<TelcoProtocol> findBySupportedOperationsContaining(String operation) {
        return protocols.values().stream()
                .filter(protocol -> protocol.getSupportedOperations() != null &&
                                     protocol.getSupportedOperations().contains(operation))
                .collect(Collectors.toList());
    }

    public TelcoProtocol save(TelcoProtocol protocol) {
        if (protocol.getId() == null) {
            protocol.setId(idGenerator.getAndIncrement());
        }
        protocols.put(protocol.getId(), protocol);
        return protocol;
    }

    public void deleteById(Long id) {
        protocols.remove(id);
    }

    public long count() {
        return protocols.size();
    }
}