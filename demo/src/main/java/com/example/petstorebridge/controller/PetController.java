package com.example.petstorebridge.controller;

import com.example.petstorebridge.dto.request.PetRequest;
import com.example.petstorebridge.dto.response.ApiResponse;
import com.example.petstorebridge.dto.response.PetResponse;
import com.example.petstorebridge.service.PetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pets")
@RequiredArgsConstructor
@Tag(name = "Pets", description = "Pet management - bridges to Swagger Petstore API")
@SecurityRequirement(name = "bearerAuth")
public class PetController {

    private final PetService petService;

    @PostMapping
    @Operation(summary = "Create a new pet", description = "Creates a pet and forwards to Petstore API")
    public ResponseEntity<ApiResponse<PetResponse>> createPet(@Valid @RequestBody PetRequest petRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(petService.createPet(petRequest));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get pet by ID", description = "Retrieves pet from Petstore API by ID")
    public ResponseEntity<ApiResponse<PetResponse>> getPetById(@PathVariable Long id) {
        return ResponseEntity.ok(petService.getPetById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing pet", description = "Updates pet in Petstore API")
    public ResponseEntity<ApiResponse<PetResponse>> updatePet(@PathVariable Long id,
                                                               @Valid @RequestBody PetRequest petRequest) {
        return ResponseEntity.ok(petService.updatePet(id, petRequest));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a pet", description = "Deletes pet from Petstore API")
    public ResponseEntity<ApiResponse<Void>> deletePet(@PathVariable Long id) {
        return ResponseEntity.ok(petService.deletePet(id));
    }
}
