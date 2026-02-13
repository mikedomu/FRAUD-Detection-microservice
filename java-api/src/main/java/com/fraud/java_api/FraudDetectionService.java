package com.fraud.java_api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;
import java.util.HashMap;

@Service
public class FraudDetectionService {

    private final RestTemplate restTemplate;

    @Value("${python.ml.url:http://localhost:8001}")
    private String pythonServiceUrl;

    public FraudDetectionService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public Map<String, Object> checkFraud(TransactionRequest request) {
        // Buduj payload dla Pythona
        Map<String, Object> payload = new HashMap<>();
        payload.put("amount", request.getAmount());
        payload.put("v1", request.getV1());
        payload.put("v2", request.getV2());
        payload.put("v3", request.getV3());
        payload.put("v4", request.getV4());
        payload.put("v5", request.getV5());
        payload.put("v6", request.getV6());
        payload.put("v7", request.getV7());
        payload.put("v8", request.getV8());
        payload.put("v9", request.getV9());
        payload.put("v10", request.getV10());
        payload.put("v11", request.getV11());
        payload.put("v12", request.getV12());
        payload.put("v13", request.getV13());
        payload.put("v14", request.getV14());
        payload.put("v15", request.getV15());
        payload.put("v16", request.getV16());
        payload.put("v17", request.getV17());
        payload.put("v18", request.getV18());
        payload.put("v19", request.getV19());
        payload.put("v20", request.getV20());
        payload.put("v21", request.getV21());
        payload.put("v22", request.getV22());
        payload.put("v23", request.getV23());
        payload.put("v24", request.getV24());
        payload.put("v25", request.getV25());
        payload.put("v26", request.getV26());
        payload.put("v27", request.getV27());
        payload.put("v28", request.getV28());

        // Wyślij do Pythona
        Map<String, Object> mlResponse = restTemplate.postForObject(
                pythonServiceUrl + "/predict",
                payload,
                Map.class
        );

        return mlResponse;
    }
}