package com.inohub.travel.hotelservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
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
    @Pattern(regexp = "^$|^[0-9]{10}$", message = "Phone number must be exactly 10 digits")
    private String phoneNumber;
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
