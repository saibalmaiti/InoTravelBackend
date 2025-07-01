package com.example.travelbookingbackend.hotelservice.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

import java.util.List;

@Data
public class UpdateRoomRequest {
    private String name;

    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer maxOccupancy;

    private List<String> features;

    @Min(value = 0, message = "Price must be positive")
    private Double pricePerNight;

    @Min(value = 1, message = "Total rooms must be at least 1")
    private Integer totalRooms;

    private List<String> imageUrls;
}