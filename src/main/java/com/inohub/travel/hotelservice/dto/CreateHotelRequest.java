package com.inohub.travel.hotelservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.util.List;

@Data
public class CreateHotelRequest {
    @NotBlank(message = "Hotel name can't be blank")
    private String name;
    @NotBlank(message = "Hotel about can't be blank")
    private String about;
    @Pattern(regexp = "^$|^[0-9]{10}$", message = "Phone number must be exactly 10 digits")
    private String phoneNumber;
    @NotBlank(message = "Hotel address can't be blank")
    private String address;
    @NotNull(message = "Location can' be null")
    @Valid
    private LocationDTO location;
    private double latitude;
    private double longitude;
    @NotEmpty(message = "At least one amenity should be there")
    private List<Long> amenityIds;
    @NotEmpty(message = "At least one tag should be there for the hotel")
    private List<Long> tagIds;
    @Valid
    private MediaDTO media;
    private List<NearbyAttractionDTO> nearbyAttractions;
}