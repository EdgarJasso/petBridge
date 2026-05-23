package com.example.petstorebridge.util;

import java.util.UUID;

public class TransactionIdGenerator {

    private TransactionIdGenerator() {}

    public static String generate() {
        return UUID.randomUUID().toString();
    }
}
