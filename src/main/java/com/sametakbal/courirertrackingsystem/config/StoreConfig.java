package com.sametakbal.courirertrackingsystem.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sametakbal.courirertrackingsystem.domain.model.Store;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
public class StoreConfig {

    private List<Store> stores = Collections.emptyList();
    private final ObjectMapper objectMapper;

    public StoreConfig(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void loadStores() {
        try {
            ClassPathResource resource = new ClassPathResource("stores.json");
            try (InputStream inputStream = resource.getInputStream()) {
                stores = objectMapper.readValue(inputStream, new TypeReference<List<Store>>() {
                });
                log.info("Loaded {} stores from stores.json", stores.size());
                stores.forEach(store -> log.debug("Store: {} at ({}, {})",
                        store.getName(), store.getLat(), store.getLng()));
            }
        } catch (IOException e) {
            log.error("Failed to load stores.json", e);
            throw new RuntimeException("Failed to load stores.json", e);
        }
    }

    public List<Store> getStores() {
        return Collections.unmodifiableList(stores);
    }
}
