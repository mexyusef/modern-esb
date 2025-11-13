package com.esb.telco.service;

import com.esb.telco.model.protocol.DiameterMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.concurrent.atomic.AtomicLong;

@Service
@Slf4j
public class DiameterService {

    private final AtomicLong processedCount = new AtomicLong(0);
    private final AtomicLong totalProcessingTime = new AtomicLong(0);

    @PostConstruct
    public void initialize() {
        log.info("Initializing Diameter Service...");
        // Diameter initialization logic would go here
    }

    public DiameterMessage processMessage(DiameterMessage message) {
        long startTime = System.currentTimeMillis();

        try {
            log.debug("Processing Diameter message: command={}, app={}",
                message.getCommandCode(), message.getApplicationId());

            // Simulate Diameter processing
            DiameterMessage response = DiameterMessage.create(
                message.getCommandCode() + 1000, // Response codes are typically 1000 higher
                message.getApplicationId(),
                message.getAvps()
            );
            response.setRequestFlag(false); // This is a response
            response.setHopByHopId(message.getHopByHopId());
            response.setEndToEndId(message.getEndToEndId());

            long processingTime = System.currentTimeMillis() - startTime;
            totalProcessingTime.addAndGet(processingTime);
            processedCount.incrementAndGet();

            log.debug("Diameter message processed successfully in {}ms", processingTime);
            return response;

        } catch (Exception e) {
            log.error("Failed to process Diameter message", e);
            throw new RuntimeException("Diameter processing failed: " + e.getMessage(), e);
        }
    }

    public long getProcessedCount() {
        return processedCount.get();
    }

    public long getTotalProcessingTime() {
        return totalProcessingTime.get();
    }
}