package com.example.petstorebridge.client;

import com.example.petstorebridge.dto.request.PetRequest;
import com.example.petstorebridge.dto.response.PetResponse;
import com.example.petstorebridge.exception.PetstoreClientException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
@Slf4j
public class PetstoreClient {

    private final RestTemplate restTemplate;

    @Value("${petstore.api.base-url}")
    private String baseUrl;

    public PetResponse createPet(PetRequest petRequest) {
        log.info("Calling Petstore API -> POST /pet");
        try {
            HttpEntity<PetRequest> entity = new HttpEntity<>(petRequest, buildHeaders());
            ResponseEntity<PetResponse> response = restTemplate.exchange(
                    baseUrl + "/pet", HttpMethod.POST, entity, PetResponse.class);
            log.info("Petstore POST /pet response status: {}", response.getStatusCode());
            return response.getBody();
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            log.error("Petstore API error on POST /pet: {} - {}", e.getStatusCode(), e.getMessage());
            throw new PetstoreClientException(e.getMessage(), e.getStatusCode().value());
        }
    }

    public PetResponse getPetById(Long petId) {
        log.info("Calling Petstore API -> GET /pet/{}", petId);
        try {
            ResponseEntity<PetResponse> response = restTemplate.exchange(
                    baseUrl + "/pet/" + petId, HttpMethod.GET,
                    new HttpEntity<>(buildHeaders()), PetResponse.class);
            log.info("Petstore GET /pet/{} response status: {}", petId, response.getStatusCode());
            return response.getBody();
        } catch (HttpClientErrorException.NotFound e) {
            throw new PetstoreClientException("Pet not found with id: " + petId, 404);
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            log.error("Petstore API error on GET /pet/{}: {} - {}", petId, e.getStatusCode(), e.getMessage());
            throw new PetstoreClientException(e.getMessage(), e.getStatusCode().value());
        }
    }

    public PetResponse updatePet(PetRequest petRequest) {
        log.info("Calling Petstore API -> PUT /pet");
        try {
            HttpEntity<PetRequest> entity = new HttpEntity<>(petRequest, buildHeaders());
            ResponseEntity<PetResponse> response = restTemplate.exchange(
                    baseUrl + "/pet", HttpMethod.PUT, entity, PetResponse.class);
            log.info("Petstore PUT /pet response status: {}", response.getStatusCode());
            return response.getBody();
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            log.error("Petstore API error on PUT /pet: {} - {}", e.getStatusCode(), e.getMessage());
            throw new PetstoreClientException(e.getMessage(), e.getStatusCode().value());
        }
    }

    public void deletePet(Long petId) {
        log.info("Calling Petstore API -> DELETE /pet/{}", petId);
        try {
            restTemplate.exchange(
                    baseUrl + "/pet/" + petId, HttpMethod.DELETE,
                    new HttpEntity<>(buildHeaders()), Void.class);
            log.info("Petstore DELETE /pet/{} completed successfully", petId);
        } catch (HttpClientErrorException.NotFound e) {
            throw new PetstoreClientException("Pet not found with id: " + petId, 404);
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            log.error("Petstore API error on DELETE /pet/{}: {} - {}", petId, e.getStatusCode(), e.getMessage());
            throw new PetstoreClientException(e.getMessage(), e.getStatusCode().value());
        }
    }

    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Accept", MediaType.APPLICATION_JSON_VALUE);
        return headers;
    }
}
