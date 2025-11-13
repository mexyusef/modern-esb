package com.esb.telco.service;

import com.esb.telco.model.protocol.SIPMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service
@Slf4j
public class SIPService {

    private final AtomicLong processedCount = new AtomicLong(0);
    private final AtomicLong totalProcessingTime = new AtomicLong(0);

    @PostConstruct
    public void initialize() {
        log.info("Initializing SIP Service...");
        // SIP initialization logic would go here
    }

    public SIPMessage processMessage(SIPMessage message) {
        long startTime = System.currentTimeMillis();

        try {
            log.debug("Processing SIP message: method={}, uri={}, callId={}",
                message.getMethod(), message.getUri(), message.getCallId());

            // Simulate SIP processing
            SIPMessage response = createSIPResponse(message);

            long processingTime = System.currentTimeMillis() - startTime;
            totalProcessingTime.addAndGet(processingTime);
            processedCount.incrementAndGet();

            log.debug("SIP message processed successfully in {}ms", processingTime);
            return response;

        } catch (Exception e) {
            log.error("Failed to process SIP message", e);
            throw new RuntimeException("SIP processing failed: " + e.getMessage(), e);
        }
    }

    private SIPMessage createSIPResponse(SIPMessage request) {
        Map<String, String> responseHeaders = new HashMap<>(request.getHeaders());

        // Determine response based on method
        String responseStatus;
        switch (request.getMethod().toUpperCase()) {
            case "INVITE":
                responseStatus = "200 OK";
                break;
            case "REGISTER":
                responseStatus = "200 OK";
                break;
            case "BYE":
                responseStatus = "200 OK";
                break;
            case "OPTIONS":
                responseStatus = "200 OK";
                break;
            default:
                responseStatus = "501 Not Implemented";
        }

        responseHeaders.put("CSeq", request.getCseq().replaceFirst("\\d+", getNextCseq(request.getCseq())));

        return SIPMessage.builder()
                .method(responseStatus)
                .uri(request.getUri())
                .version("SIP/2.0")
                .headers(responseHeaders)
                .callId(request.getCallId())
                .from(request.getFrom())
                .to(request.getTo())
                .cseq(responseHeaders.get("CSeq"))
                .via(request.getVia())
                .build();
    }

    private String getNextCseq(String currentCseq) {
        try {
            String[] parts = currentCseq.split(" ", 2);
            if (parts.length >= 1) {
                long seq = Long.parseLong(parts[0]);
                return String.valueOf(seq + 1) + (parts.length > 1 ? " " + parts[1] : "");
            }
        } catch (NumberFormatException e) {
            log.warn("Invalid CSeq format: {}", currentCseq);
        }
        return "1 " + currentCseq;
    }

    public long getProcessedCount() {
        return processedCount.get();
    }

    public long getTotalProcessingTime() {
        return totalProcessingTime.get();
    }
}