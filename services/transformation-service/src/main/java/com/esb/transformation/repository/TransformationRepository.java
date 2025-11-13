package com.esb.transformation.repository;

import com.esb.transformation.model.Transformation;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class TransformationRepository {

    private final Map<Long, Transformation> transformations = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public List<Transformation> findAll() {
        return new ArrayList<>(transformations.values());
    }

    public List<Transformation> findAllActive() {
        return transformations.values().stream()
                .filter(transformation -> Boolean.TRUE.equals(transformation.getActive()))
                .collect(Collectors.toList());
    }

    public Optional<Transformation> findById(Long id) {
        return Optional.ofNullable(transformations.get(id));
    }

    public Optional<Transformation> findByNameAndActive(String name, boolean active) {
        return transformations.values().stream()
                .filter(transformation -> name.equals(transformation.getName()) && active == transformation.getActive())
                .findFirst();
    }

    public Optional<Transformation> findByName(String name) {
        return transformations.values().stream()
                .filter(transformation -> name.equals(transformation.getName()))
                .findFirst();
    }

    public Transformation findBySourceFormatAndTargetFormat(String sourceFormat, String targetFormat) {
        return transformations.values().stream()
                .filter(transformation -> sourceFormat.equals(transformation.getSourceFormat()) &&
                                         targetFormat.equals(transformation.getTargetFormat()))
                .findFirst()
                .orElse(null);
    }

    public List<Transformation> findBySourceFormatAndActive(String sourceFormat, boolean active) {
        return transformations.values().stream()
                .filter(transformation -> sourceFormat.equals(transformation.getSourceFormat()) &&
                                         active == transformation.getActive())
                .collect(Collectors.toList());
    }

    public List<Transformation> findByTargetFormatAndActive(String targetFormat, boolean active) {
        return transformations.values().stream()
                .filter(transformation -> targetFormat.equals(transformation.getTargetFormat()) &&
                                         active == transformation.getActive())
                .collect(Collectors.toList());
    }

    public boolean existsByName(String name) {
        return transformations.values().stream()
                .anyMatch(transformation -> name.equals(transformation.getName()));
    }

    public List<Transformation> findByVersion(String version) {
        return transformations.values().stream()
                .filter(transformation -> version.equals(transformation.getVersion()))
                .collect(Collectors.toList());
    }

    public Transformation save(Transformation transformation) {
        if (transformation.getId() == null) {
            transformation.setId(idGenerator.getAndIncrement());
        }
        transformations.put(transformation.getId(), transformation);
        return transformation;
    }

    public void deleteById(Long id) {
        transformations.remove(id);
    }

    public long count() {
        return transformations.size();
    }
}