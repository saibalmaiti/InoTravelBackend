package com.example.travelbookingbackend.hotelservice.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class MediaDTO {
    @Size(min = 1, max = 5, message = "At least one and maximum 5 images should be there")
    private List<String> imageUrls;
    private String videoUrl;
}