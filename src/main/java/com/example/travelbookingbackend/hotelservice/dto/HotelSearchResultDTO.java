package com.example.travelbookingbackend.hotelservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HotelSearchResultDTO {

    private Long id;
    private String name;
    private String description;

    private String state;
    private String district;
    private String city;
    private String area;
    private String pincode;

    private List<String> photoUrls; // Up to 5 hotel images

    private List<String> tags; // e.g., "Couple Friendly", "Family", etc.

    private double startingPrice; // Lowest room price

    private boolean available; // True if at least one room is available for the given dates
}
