package com.example.travelbookingbackend.hotelservice.dto;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateHotelRequest {
    private String name;
    private String about;
    private String address;
    private Double latitude;
    private Double longitude;

    @Valid
    private LocationDTO location;

    private List<Long> amenityIds;
    private List<Long> tagIds;

    @Valid
    private UpdateMediaDTO media;

    private List<NearbyAttractionDTO> nearbyAttractions;
}
