package com.example.petstorebridge.service;

import com.example.petstorebridge.client.PetstoreClient;
import com.example.petstorebridge.dto.request.PetRequest;
import com.example.petstorebridge.dto.response.ApiResponse;
import com.example.petstorebridge.dto.response.PetResponse;
import com.example.petstorebridge.util.TransactionIdGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class PetService {

    private final PetstoreClient petstoreClient;
    private final TransactionLogService transactionLogService;
    private final ObjectMapper objectMapper;

    public ApiResponse<PetResponse> createPet(PetRequest petRequest) {
        String transactionId = TransactionIdGenerator.generate();
        LocalDateTime dateCreated = LocalDateTime.now();
        String requestPayload = toJson(petRequest);

        log.info("[{}] CREATE_PET - Request received: {}", transactionId, requestPayload);

        PetResponse petResponse = petstoreClient.createPet(petRequest);
        String responsePayload = toJson(petResponse);

        log.info("[{}] CREATE_PET - External response: {}", transactionId, responsePayload);
        transactionLogService.save(transactionId, "CREATE_PET", requestPayload, responsePayload, "SUCCESS");

        ApiResponse<PetResponse> response = ApiResponse.<PetResponse>builder()
                .transactionId(transactionId)
                .dateCreated(dateCreated)
                .message("Pet created successfully")
                .data(petResponse)
                .build();

        printTransaction(transactionId, "CREATE_PET", response);
        return response;
    }

    public ApiResponse<PetResponse> getPetById(Long petId) {
        String transactionId = TransactionIdGenerator.generate();
        LocalDateTime dateCreated = LocalDateTime.now();

        log.info("[{}] GET_PET - Request received for petId: {}", transactionId, petId);

        PetResponse petResponse = petstoreClient.getPetById(petId);
        String responsePayload = toJson(petResponse);

        log.info("[{}] GET_PET - External response: {}", transactionId, responsePayload);
        transactionLogService.save(transactionId, "GET_PET", "petId=" + petId, responsePayload, "SUCCESS");

        ApiResponse<PetResponse> response = ApiResponse.<PetResponse>builder()
                .transactionId(transactionId)
                .dateCreated(dateCreated)
                .message("Pet retrieved successfully")
                .data(petResponse)
                .build();

        printTransaction(transactionId, "GET_PET", response);
        return response;
    }

    public ApiResponse<PetResponse> updatePet(Long petId, PetRequest petRequest) {
        String transactionId = TransactionIdGenerator.generate();
        LocalDateTime dateCreated = LocalDateTime.now();
        petRequest.setId(petId);
        String requestPayload = toJson(petRequest);

        log.info("[{}] UPDATE_PET - Request received: {}", transactionId, requestPayload);

        PetResponse petResponse = petstoreClient.updatePet(petRequest);
        String responsePayload = toJson(petResponse);

        log.info("[{}] UPDATE_PET - External response: {}", transactionId, responsePayload);
        transactionLogService.save(transactionId, "UPDATE_PET", requestPayload, responsePayload, "SUCCESS");

        ApiResponse<PetResponse> response = ApiResponse.<PetResponse>builder()
                .transactionId(transactionId)
                .dateCreated(dateCreated)
                .message("Pet updated successfully")
                .data(petResponse)
                .build();

        printTransaction(transactionId, "UPDATE_PET", response);
        return response;
    }

    public ApiResponse<Void> deletePet(Long petId) {
        String transactionId = TransactionIdGenerator.generate();
        LocalDateTime dateCreated = LocalDateTime.now();

        log.info("[{}] DELETE_PET - Request received for petId: {}", transactionId, petId);

        petstoreClient.deletePet(petId);

        log.info("[{}] DELETE_PET - Pet deleted successfully", transactionId);
        transactionLogService.save(transactionId, "DELETE_PET", "petId=" + petId, "Deleted", "SUCCESS");

        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .transactionId(transactionId)
                .dateCreated(dateCreated)
                .message("Pet deleted successfully")
                .data(null)
                .build();

        printTransaction(transactionId, "DELETE_PET", response);
        return response;
    }

    private void printTransaction(String transactionId, String operation, ApiResponse<?> response) {
        System.out.println("============================================================");
        System.out.println("  TRANSACTION ID : " + transactionId);
        System.out.println("  OPERATION      : " + operation);
        System.out.println("  DATE CREATED   : " + response.getDateCreated());
        System.out.println("  MESSAGE        : " + response.getMessage());
        System.out.println("  DATA           : " + toJson(response.getData()));
        System.out.println("============================================================");
    }

    private String toJson(Object obj) {
        if (obj == null) return "null";
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return obj.toString();
        }
    }
}
