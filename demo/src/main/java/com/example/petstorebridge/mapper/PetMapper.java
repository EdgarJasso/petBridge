package com.example.petstorebridge.mapper;

import com.example.petstorebridge.dto.request.PetRequest;
import com.example.petstorebridge.dto.response.PetResponse;
import org.springframework.stereotype.Component;

@Component
public class PetMapper {

    public PetResponse toResponse(PetRequest request) {
        return PetResponse.builder()
                .id(request.getId())
                .category(request.getCategory())
                .name(request.getName())
                .photoUrls(request.getPhotoUrls())
                .tags(request.getTags())
                .status(request.getStatus())
                .build();
    }
}
