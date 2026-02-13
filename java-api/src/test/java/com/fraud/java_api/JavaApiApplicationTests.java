package com.fraud.java_api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class JavaApiApplicationTests {

    @Test
    public void contextLoads() {
        // Test that Spring context loads successfully
        assertTrue(true);
    }

    @Test
    public void transactionRequestHasCorrectFields() {
        TransactionRequest request = new TransactionRequest();
        request.setAmount(149.99);
        request.setV1(-1.35);
        request.setV14(5.0);

        assertEquals(149.99, request.getAmount());
        assertEquals(-1.35, request.getV1());
        assertEquals(5.0, request.getV14());
    }

    @Test
    public void transactionRequestDefaultValues() {
        TransactionRequest request = new TransactionRequest();
        assertEquals(0.0, request.getAmount());
        assertEquals(0.0, request.getV1());
        assertEquals(0.0, request.getV28());
    }
}