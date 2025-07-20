package com.example.travelbookingbackend.hotelservice.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateRoomRequest {

    @NotBlank(message = "Provide a room name value")
    private String name;

    @Min(value = 1, message = "Room occupancy must be greater than 1")
    private int maxOccupancy;

    @NotNull(message = "Provide a few valid room features")
    private List<@NotBlank String> features;

    @Min(value = 1, message = "Total room should be more than 1")
    private int totalRooms;

    @Positive(message = "Provide a positive price value")
    private double price;

    @Size(min = 1, max = 2, message = "Provide 1 or 2 room images")
    private List<@NotBlank String> imageUrls;
}
