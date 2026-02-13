package com.fraud.java_api;

import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api")
public class TransactionController {

    private final FraudDetectionService fraudDetectionService;

    public TransactionController(FraudDetectionService fraudDetectionService) {
        this.fraudDetectionService = fraudDetectionService;
    }

    @PostMapping("/transaction")
    public Map<String, Object> checkTransaction(@RequestBody TransactionRequest request) {
        try {
            Map<String, Object> mlResult = fraudDetectionService.checkFraud(request);

            Map<String, Object> response = new HashMap<>();
            response.put("amount", request.getAmount());
            response.put("fraud", mlResult.get("fraud"));
            response.put("probability", mlResult.get("probability"));
            response.put("status", (boolean) mlResult.get("fraud") ? "BLOCKED" : "APPROVED");

            return response;
        } catch (Exception e) {
            return Map.of(
                "status", "ERROR",
                "message", "ML service unavailable: " + e.getMessage()
            );
        }
    }
}