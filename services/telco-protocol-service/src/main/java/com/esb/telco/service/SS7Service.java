package com.esb.telco.service;

import com.esb.telco.model.protocol.SS7Message;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.concurrent.atomic.AtomicLong;

@Service
@Slf4j
public class SS7Service {

    private final AtomicLong processedCount = new AtomicLong(0);
    private final AtomicLong totalProcessingTime = new AtomicLong(0);

    @PostConstruct
    public void initialize() {
        log.info("Initializing SS7 Service...");
        // SS7 initialization logic would go here
    }

    public SS7Message processMessage(SS7Message message) {
        long startTime = System.currentTimeMillis();

        try {
            log.debug("Processing SS7 message: operation={}, src={}, dst={}",
                message.getOperation(), message.getSourcePointCode(), message.getDestinationPointCode());

            // Simulate SS7 processing
            SS7Message response = SS7Message.create(
                message.getOperation() + "_RESPONSE",
                message.getParameters()
            );
            response.setSourcePointCode(message.getDestinationPointCode());
            response.setDestinationPointCode(message.getSourcePointCode());

            long processingTime = System.currentTimeMillis() - startTime;
            totalProcessingTime.addAndGet(processingTime);
            processedCount.incrementAndGet();

            log.debug("SS7 message processed successfully in {}ms", processingTime);
            return response;

        } catch (Exception e) {
            log.error("Failed to process SS7 message", e);
            throw new RuntimeException("SS7 processing failed: " + e.getMessage(), e);
        }
    }

    public long getProcessedCount() {
        return processedCount.get();
    }

    public long getTotalProcessingTime() {
        return totalProcessingTime.get();
    }
}