package com.example.petstorebridge.dto.request;

import com.example.petstorebridge.dto.CategoryDto;
import com.example.petstorebridge.dto.TagDto;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class PetRequest {

    private Long id;

    private CategoryDto category;

    @NotBlank(message = "Pet name is required")
    private String name;

    private List<String> photoUrls;

    private List<TagDto> tags;

    private String status;
}
