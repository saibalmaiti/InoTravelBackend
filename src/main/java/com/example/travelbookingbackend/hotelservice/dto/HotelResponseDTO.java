package com.example.travelbookingbackend.hotelservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HotelResponseDTO {
    private Long id;
    private String name;
    private String address;
    private String about;
    private LocationDTO location;
    private double latitude;
    private double longitude;
    private List<String> imageUrls;
    private String videoUrl;
    private List<String> tags;
    private List<AmenityDTO> amenities;
    private List<NearbyAttractionDTO> nearbyAttractions;
}
