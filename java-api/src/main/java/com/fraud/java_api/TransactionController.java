package com.fraud.java_api;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TransactionController {

    @PostMapping("/transaction")
    public Map<String, Object> checkTransaction(@RequestBody TransactionRequest request) {
        // Na razie dummy response - w dniu 4 podepniemy Pythona
        return Map.of(
            "status", "received",
            "amount", request.getAmount(),
            "message", "Transaction received, fraud check pending"
        );
    }
}