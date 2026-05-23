package com.example.petstorebridge.service;

import com.example.petstorebridge.entity.TransactionLog;
import com.example.petstorebridge.repository.TransactionLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionLogService {

    private final TransactionLogRepository repository;

    public TransactionLog save(String transactionId, String operationType,
                               String requestPayload, String responsePayload, String status) {
        TransactionLog transactionLog = TransactionLog.builder()
                .transactionId(transactionId)
                .operationType(operationType)
                .requestPayload(requestPayload)
                .responsePayload(responsePayload)
                .status(status)
                .dateCreated(LocalDateTime.now())
                .build();

        TransactionLog saved = repository.save(transactionLog);
        log.info("Transaction persisted -> id: {}, transactionId: {}, operation: {}, status: {}",
                saved.getId(), transactionId, operationType, status);
        return saved;
    }
}
