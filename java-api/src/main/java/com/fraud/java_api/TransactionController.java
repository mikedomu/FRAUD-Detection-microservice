package com.fraud.java_api;

import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class TransactionController {

    private final FraudDetectionService fraudDetectionService;
    private final List<Map<String, Object>> transactionHistory = new ArrayList<>();

    public TransactionController(FraudDetectionService fraudDetectionService) {
        this.fraudDetectionService = fraudDetectionService;
    }

    @PostMapping("/transaction")
    public Map<String, Object> checkTransaction(@RequestBody TransactionRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> mlResult = fraudDetectionService.checkFraud(request);

            Map<String, Object> xgb = (Map<String, Object>) mlResult.get("xgboost");
            Map<String, Object> nn = (Map<String, Object>) mlResult.get("neural_network");

            response.put("id", transactionHistory.size() + 1);
            response.put("amount", request.getAmount());
            response.put("xgboost", xgb);
            response.put("neural_network", nn);
            response.put("status", (boolean) xgb.get("fraud") || (boolean) nn.get("fraud") ? "BLOCKED" : "APPROVED");
            response.put("timestamp", LocalDateTime.now().toString());

        } catch (Exception e) {
            response.put("id", transactionHistory.size() + 1);
            response.put("amount", request.getAmount());
            response.put("status", "ERROR");
            response.put("message", "ML service unavailable");
            response.put("timestamp", LocalDateTime.now().toString());
        }

        transactionHistory.add(0, response);
        return response;
    }

    @GetMapping("/transactions")
    public List<Map<String, Object>> getTransactions() {
        return transactionHistory;
    }

    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        long total = transactionHistory.size();
        long frauds = transactionHistory.stream()
                .filter(t -> "BLOCKED".equals(t.get("status")))
                .count();
        long approved = transactionHistory.stream()
                .filter(t -> "APPROVED".equals(t.get("status")))
                .count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("frauds", frauds);
        stats.put("approved", approved);
        stats.put("fraudRate", total > 0 ? Math.round((double) frauds / total * 10000.0) / 100.0 : 0);
        return stats;
    }
}